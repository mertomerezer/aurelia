package app.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Geçici uygulama içi menü kataloğu; uygulama kapanınca başlangıç verisine döner. */
public final class MenuStore {

    public record MenuProduct(int id, String name, String category, double price, boolean available) {
    }

    public record ProductDraft(String name, String category, double price, boolean available) {
    }

    private final List<MenuProduct> products = new ArrayList<>(List.of(
            new MenuProduct(1, "Espresso", "Sıcak içecek", 65, true),
            new MenuProduct(2, "Americano", "Sıcak içecek", 75, true),
            new MenuProduct(3, "Cappuccino", "Sıcak içecek", 85, true),
            new MenuProduct(4, "Latte", "Sıcak içecek", 90, true),
            new MenuProduct(5, "Çay", "Sıcak içecek", 30, true),
            new MenuProduct(6, "Iced Latte", "Soğuk içecek", 95, true),
            new MenuProduct(7, "Limonata", "Soğuk içecek", 70, true),
            new MenuProduct(8, "Cheesecake", "Tatlı", 120, true),
            new MenuProduct(9, "Brownie", "Tatlı", 100, true),
            new MenuProduct(10, "Maraş Dondurması", "Tatlı", 250, true)
    ));
    private int nextId = 11;

    public synchronized List<MenuProduct> getProducts() {
        return List.copyOf(products);
    }

    public synchronized List<MenuProduct> getAvailableProducts() {
        return products.stream().filter(MenuProduct::available).toList();
    }

    public synchronized MenuProduct addProduct(ProductDraft draft) {
        validate(draft);
        MenuProduct product = new MenuProduct(
                nextId++, draft.name().trim(), draft.category(), draft.price(), draft.available()
        );
        products.add(product);
        return product;
    }

    public synchronized boolean updateProduct(int id, ProductDraft draft) {
        validate(draft);
        Optional<Integer> index = indexOf(id);
        if (index.isEmpty()) return false;
        products.set(index.get(), new MenuProduct(
                id, draft.name().trim(), draft.category(), draft.price(), draft.available()
        ));
        return true;
    }

    public synchronized boolean removeProduct(int id) {
        return indexOf(id).map(index -> {
            products.remove((int) index);
            return true;
        }).orElse(false);
    }

    private Optional<Integer> indexOf(int id) {
        for (int index = 0; index < products.size(); index++) {
            if (products.get(index).id() == id) return Optional.of(index);
        }
        return Optional.empty();
    }

    private void validate(ProductDraft draft) {
        if (draft == null || draft.name() == null || draft.name().isBlank()
                || draft.category() == null || draft.category().isBlank()
                || !Double.isFinite(draft.price()) || draft.price() < 0) {
            throw new IllegalArgumentException("Ürün bilgileri geçersiz.");
        }
    }
}
