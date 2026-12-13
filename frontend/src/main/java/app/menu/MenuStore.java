package app.menu;

import model.Product;
import model.ProductCategory;
import service.ProductService;

import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

/** Frontend adapter. ProductService and its custom linked list are the source of truth. */
public final class MenuStore {
    public record MenuProduct(int id, String name, String category, double price, boolean available) { }
    public record ProductDraft(String name, String category, double price, boolean available) { }

    private final ProductService productService;
    private final String filePath;
    private final Path imageDirectory;
    private String lastErrorMessage = "";

    public MenuStore(ProductService productService, String filePath) {
        this.productService = Objects.requireNonNull(productService, "productService");
        if (filePath == null || filePath.isBlank()) throw new IllegalArgumentException("Ürün dosya yolu gerekli.");
        this.filePath = filePath;
        Path productFile = Path.of(filePath).toAbsolutePath().normalize();
        this.imageDirectory = productFile.getParent().resolve("products-image");

        if (!productService.loadFromFile(filePath)) {
            throw new IllegalStateException(productService.getLastErrorMessage());
        }
        if (!new File(filePath).exists() && !productService.saveToFile(filePath)) {
            throw new IllegalStateException(productService.getLastErrorMessage());
        }
    }

    public synchronized String getLastErrorMessage() {
        return lastErrorMessage;
    }

    /** Returns the URI for a product-ID-named image, or null if no image is installed. */
    public synchronized String getProductImageUri(int productId) {
        String[] extensions = {"jpeg", "jpg", "png", "webp"};
        for (String extension : extensions) {
            Path image = imageDirectory.resolve(productId + "." + extension);
            if (Files.isRegularFile(image)) return image.toUri().toString();
        }
        return null;
    }

    /** Copies an admin-selected JPEG/PNG into the shared data image directory. */
    public synchronized boolean saveProductImage(int productId, Path source) {
        lastErrorMessage = "";
        if (productId <= 0 || source == null || !Files.isRegularFile(source)) {
            lastErrorMessage = "Ürün fotoğrafı bulunamadı.";
            return false;
        }

        String fileName = source.getFileName().toString();
        int extensionStart = fileName.lastIndexOf('.');
        String extension = extensionStart < 0
                ? ""
                : fileName.substring(extensionStart + 1).toLowerCase(java.util.Locale.ROOT);
        if (!extension.equals("jpg") && !extension.equals("jpeg") && !extension.equals("png")) {
            lastErrorMessage = "Yalnızca JPG, JPEG veya PNG fotoğrafları kullanılabilir.";
            return false;
        }

        try {
            if (javax.imageio.ImageIO.read(source.toFile()) == null) {
                lastErrorMessage = "Seçilen dosya geçerli bir fotoğraf değil.";
                return false;
            }

            Files.createDirectories(imageDirectory);
            Path target = imageDirectory.resolve(productId + "." + extension);
            Path temporary = imageDirectory.resolve(productId + "." + extension + ".tmp");
            Files.copy(source, temporary, StandardCopyOption.REPLACE_EXISTING);
            try {
                Files.move(temporary, target,
                        StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }

            for (String oldExtension : new String[]{"jpg", "jpeg", "png", "webp"}) {
                Path oldImage = imageDirectory.resolve(productId + "." + oldExtension);
                if (!oldImage.equals(target)) Files.deleteIfExists(oldImage);
            }
            return true;
        } catch (IOException exception) {
            lastErrorMessage = "Fotoğraf kaydedilemedi: " + exception.getMessage();
            return false;
        }
    }

    public synchronized MenuProduct[] getProducts() {
        return convert(productService.getAllProducts());
    }

    public synchronized MenuProduct[] getAvailableProducts() {
        Product[] products = productService.getAllProducts();
        int count = 0;
        for (Product product : products) if (product.isAvailable()) count++;
        MenuProduct[] available = new MenuProduct[count];
        int index = 0;
        for (Product product : products) {
            if (product.isAvailable()) available[index++] = toMenuProduct(product);
        }
        return available;
    }

    public synchronized MenuProduct addProduct(ProductDraft draft) {
        lastErrorMessage = "";
        try {
            ProductCategory category = toCategory(draft.category());
            int id = nextId();
            if (!productService.addProduct(id, draft.name(), category, draft.price(), draft.available())) {
                lastErrorMessage = "Ürün eklenemedi.";
                return null;
            }
            if (!saveOrRollbackAdd(id)) return null;
            return toMenuProduct(productService.findProductById(id));
        } catch (IllegalArgumentException exception) {
            lastErrorMessage = exception.getMessage();
            return null;
        }
    }

    public synchronized boolean updateProduct(int id, ProductDraft draft) {
        lastErrorMessage = "";
        Product previous = productService.findProductById(id);
        if (previous == null) {
            lastErrorMessage = "Düzenlenecek ürün bulunamadı.";
            return false;
        }
        try {
            ProductCategory category = toCategory(draft.category());
            if (!productService.updateProduct(id, draft.name(), category, draft.price(), draft.available())) {
                lastErrorMessage = "Ürün güncellenemedi.";
                return false;
            }
            if (productService.saveToFile(filePath)) return true;

            lastErrorMessage = productService.getLastErrorMessage();
            productService.updateProduct(id, previous.getName(), previous.getCategory(),
                    previous.getPrice(), previous.isAvailable());
            productService.saveToFile(filePath);
            return false;
        } catch (IllegalArgumentException exception) {
            lastErrorMessage = exception.getMessage();
            return false;
        }
    }

    public synchronized boolean removeProduct(int id) {
        lastErrorMessage = "";
        Product previous = productService.findProductById(id);
        if (previous == null || !productService.removeProduct(id)) {
            lastErrorMessage = "Silinecek ürün bulunamadı.";
            return false;
        }
        if (productService.saveToFile(filePath)) return true;

        lastErrorMessage = productService.getLastErrorMessage();
        productService.addProduct(previous.getId(), previous.getName(), previous.getCategory(),
                previous.getPrice(), previous.isAvailable());
        productService.saveToFile(filePath);
        return false;
    }

    private boolean saveOrRollbackAdd(int id) {
        if (productService.saveToFile(filePath)) return true;
        lastErrorMessage = productService.getLastErrorMessage();
        productService.removeProduct(id);
        productService.saveToFile(filePath);
        return false;
    }

    private int nextId() {
        int next = 1;
        for (Product product : productService.getAllProducts()) {
            if (product.getId() >= next) next = product.getId() + 1;
        }
        return next;
    }

    private MenuProduct[] convert(Product[] products) {
        MenuProduct[] result = new MenuProduct[products.length];
        for (int index = 0; index < products.length; index++) result[index] = toMenuProduct(products[index]);
        return result;
    }

    private MenuProduct toMenuProduct(Product product) {
        if (product == null) return null;
        return new MenuProduct(product.getId(), product.getName(), categoryLabel(product.getCategory()),
                product.getPrice(), product.isAvailable());
    }

    private ProductCategory toCategory(String label) {
        if (label == null) throw new IllegalArgumentException("Ürün kategorisi seçilmeli.");
        return switch (label) {
            case "Tatlı" -> ProductCategory.TATLILAR;
            case "Soğuk içecek" -> ProductCategory.SOGUK_ICECEK;
            case "Sıcak içecek" -> ProductCategory.SICAK_ICECEK;
            case "Atıştırmalıklar" -> ProductCategory.ATISTIRMALIKLAR;
            default -> throw new IllegalArgumentException("Bilinmeyen ürün kategorisi: " + label);
        };
    }

    private String categoryLabel(ProductCategory category) {
        return switch (category) {
            case TATLILAR -> "Tatlı";
            case SOGUK_ICECEK -> "Soğuk içecek";
            case SICAK_ICECEK -> "Sıcak içecek";
            case ATISTIRMALIKLAR -> "Atıştırmalıklar";
        };
    }
}
