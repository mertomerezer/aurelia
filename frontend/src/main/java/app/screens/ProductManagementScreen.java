package app.screens;

import app.ui.EmptyState;
import app.menu.MenuStore;
import app.menu.MenuStore.MenuProduct;
import app.menu.MenuStore.ProductDraft;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import java.io.File;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;

/** Admin ekranı, MenuStore adaptörü üzerinden backend ProductService verisini yönetir. */
public class ProductManagementScreen extends BorderPane {

    private static final String[] CATEGORIES = {"Sıcak içecek", "Soğuk içecek", "Tatlı", "Atıştırmalıklar"};
    private final MenuStore menuStore;
    private final VBox productList = new VBox(10);
    private final TextField searchField = new TextField();

    public ProductManagementScreen(MenuStore menuStore, Runnable onBack) {
        this.menuStore = Objects.requireNonNull(menuStore, "menuStore");
        Objects.requireNonNull(onBack, "onBack");
        getStyleClass().add("admin-page");
        setPadding(new Insets(24, 32, 24, 32));

        Button backButton = new Button("‹");
        backButton.getStyleClass().add("back-button");
        backButton.setAccessibleText("Yönetim paneline dön");
        backButton.setOnAction(event -> onBack.run());

        Label brand = new Label("AURELIA ROASTERY");
        brand.getStyleClass().add("admin-brand");
        VBox heading = new VBox(4, brand);
        heading.setAlignment(Pos.CENTER);
        StackPane header = new StackPane(heading);
        HBox navigation = new HBox(backButton);
        navigation.setAlignment(Pos.CENTER_LEFT);
        header.getChildren().add(navigation);
        StackPane.setAlignment(navigation, Pos.TOP_LEFT);
        header.setPadding(new Insets(0, 0, 24, 0));
        header.setMaxWidth(Double.MAX_VALUE);
        setTop(header);
        BorderPane.setAlignment(header, Pos.TOP_CENTER);

        Label title = new Label("Menü ve ürünler");
        title.getStyleClass().add("admin-title");
        Label description = new Label("Ürün ve fiyat değişiklikleri Garson menüsünde de uygulanır.");
        description.getStyleClass().add("admin-description");

        searchField.setPromptText("Ürün veya kategori ara...");
        searchField.getStyleClass().add("product-search");
        searchField.textProperty().addListener((observable, oldValue, newValue) -> renderProducts());

        Button addButton = new Button("+ Ürün ekle");
        addButton.getStyleClass().add("admin-add-button");
        addButton.setOnAction(event -> showProductDialog(null));
        HBox toolbar = new HBox(12, searchField, addButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        productList.setFillWidth(true);
        ScrollPane scroll = new ScrollPane(productList);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("barista-ticket-scroll");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox content = new VBox(14, title, description, toolbar, scroll);
        content.setFillWidth(true);
        content.setMaxWidth(1280);
        setCenter(content);
        renderProducts();
    }

    private void renderProducts() {
        productList.getChildren().clear();
        String query = searchField.getText() == null ? ""
                : searchField.getText().trim().toLowerCase(Locale.forLanguageTag("tr-TR"));
        for (MenuProduct product : menuStore.getProducts()) {
            if (query.isEmpty()
                    || product.name().toLowerCase(Locale.forLanguageTag("tr-TR")).contains(query)
                    || product.category().toLowerCase(Locale.forLanguageTag("tr-TR")).contains(query)) {
                productList.getChildren().add(createProductRow(product));
            }
        }

        if (productList.getChildren().isEmpty()) {
            VBox empty = query.isEmpty()
                    ? EmptyState.create("Menüde ürün yok", "Yeni ürün ekleyerek menüyü oluşturmaya başlayabilirsin.")
                    : EmptyState.create("Ürün bulunamadı", "Başka bir ürün adı veya kategori deneyebilirsin.");
            empty.getStyleClass().add("admin-empty-state");
            productList.getChildren().add(empty);
        }
    }

    private HBox createProductRow(MenuProduct product) {
        Label name = new Label(product.name());
        name.getStyleClass().add("admin-product-name");
        name.setWrapText(true);
        name.setMaxWidth(260);
        Label category = new Label(product.category());
        category.getStyleClass().add("admin-product-category");
        category.setWrapText(true);
        category.setMaxWidth(260);
        Label price = new Label(formatPrice(product.price()));
        price.getStyleClass().add("admin-product-price");
        Label availability = new Label(product.available() ? "Satışta" : "Satış dışı");
        availability.getStyleClass().addAll("admin-product-availability",
                product.available() ? "product-available" : "product-unavailable");

        VBox productInfo = new VBox(4, name, category);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button editButton = new Button("Düzenle");
        editButton.getStyleClass().add("admin-row-button");
        editButton.setOnAction(event -> showProductDialog(product));
        Button deleteButton = new Button("Sil");
        deleteButton.getStyleClass().add("admin-delete-button");
        deleteButton.setOnAction(event -> confirmDelete(product));

        HBox row = new HBox(12, productInfo, spacer, price, availability, editButton, deleteButton);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("admin-product-row");
        return row;
    }

    private void showProductDialog(MenuProduct existing) {
        boolean editing = existing != null;
        Dialog<ProductDraft> dialog = new Dialog<>();
        dialog.setTitle(editing ? "Ürünü düzenle" : "Ürün ekle");
        dialog.setHeaderText(editing ? "Ürün bilgilerini güncelle." : "Yeni ürün bilgilerini gir.");
        ButtonType cancelButton = new ButtonType("Vazgeç", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, cancelButton);

        TextField nameField = new TextField(editing ? existing.name() : "");
        nameField.setPromptText("Ürün adı");
        nameField.getStyleClass().add("input-field");
        ComboBox<String> categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll(CATEGORIES);
        categoryBox.setMaxWidth(Double.MAX_VALUE);
        categoryBox.setValue(editing ? existing.category() : CATEGORIES[0]);
        TextField priceField = new TextField(editing ? Double.toString(existing.price()) : "");
        priceField.setPromptText("Örn. 85");
        priceField.getStyleClass().add("input-field");
        CheckBox availableBox = new CheckBox("Satışta");
        availableBox.setSelected(!editing || existing.available());

        ImageView photoPreview = new ImageView();
        photoPreview.setFitWidth(150);
        photoPreview.setFitHeight(120);
        photoPreview.setPreserveRatio(true);
        photoPreview.setSmooth(true);
        Label photoPlaceholder = new Label("Fotoğraf seçilmedi");
        photoPlaceholder.getStyleClass().add("admin-photo-placeholder");
        StackPane photoPreviewFrame = new StackPane(photoPlaceholder);
        photoPreviewFrame.setMinSize(160, 130);
        photoPreviewFrame.setPrefSize(160, 130);
        photoPreviewFrame.setMaxSize(160, 130);
        photoPreviewFrame.getStyleClass().add("admin-photo-preview");
        Path[] selectedPhoto = {null};
        if (editing) {
            String currentImageUri = menuStore.getProductImageUri(existing.id());
            if (currentImageUri != null) {
                Image currentImage = new Image(currentImageUri, 150, 120, true, true, true);
                if (!currentImage.isError()) {
                    photoPreview.setImage(currentImage);
                    photoPreviewFrame.getChildren().setAll(photoPreview);
                }
            }
        }
        Button choosePhotoButton = new Button("Fotoğraf seç");
        choosePhotoButton.getStyleClass().add("admin-row-button");
        Label photoFileName = new Label("JPG, JPEG veya PNG");
        photoFileName.getStyleClass().add("admin-product-category");
        photoFileName.setWrapText(true);
        choosePhotoButton.setOnAction(event -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Ürün fotoğrafı seç");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                    "Fotoğraflar (JPG, JPEG, PNG)", "*.jpg", "*.jpeg", "*.png"));
            File initialDirectory = new File("data/products-image");
            if (initialDirectory.isDirectory()) chooser.setInitialDirectory(initialDirectory);
            File selectedFile = chooser.showOpenDialog(dialog.getOwner());
            if (selectedFile == null) return;

            selectedPhoto[0] = selectedFile.toPath();
            Image preview = new Image(selectedFile.toURI().toString(), 150, 120, true, true, true);
            if (preview.isError()) {
                selectedPhoto[0] = null;
                showPhotoError("Seçilen dosya önizlenemedi. JPG, JPEG veya PNG bir görsel seç.");
                return;
            }
            photoPreview.setImage(preview);
            photoPreviewFrame.getChildren().setAll(photoPreview);
            photoFileName.setText(selectedFile.getName());
        });
        VBox photoControls = new VBox(8, choosePhotoButton, photoFileName);
        photoControls.setAlignment(Pos.CENTER_LEFT);
        HBox photoField = new HBox(12, photoPreviewFrame, photoControls);
        photoField.setAlignment(Pos.CENTER_LEFT);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.add(new Label("Ürün adı"), 0, 0);
        form.add(nameField, 1, 0);
        form.add(new Label("Kategori"), 0, 1);
        form.add(categoryBox, 1, 1);
        form.add(new Label("Fiyat (₺)"), 0, 2);
        form.add(priceField, 1, 2);
        form.add(availableBox, 1, 3);
        form.add(new Label("Ürün fotoğrafı"), 0, 4);
        form.add(photoField, 1, 4);
        GridPane.setHgrow(nameField, Priority.ALWAYS);
        GridPane.setHgrow(categoryBox, Priority.ALWAYS);
        GridPane.setHgrow(priceField, Priority.ALWAYS);
        dialog.getDialogPane().setContent(form);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        saveButton.setText(editing ? "Kaydet" : "Ekle");
        saveButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            if (nameField.getText().isBlank() || !isValidPrice(priceField.getText())) {
                Alert error = new Alert(Alert.AlertType.WARNING);
                error.setTitle("Ürün bilgilerini kontrol et");
                error.setHeaderText("Ürün adı ve fiyat gerekli.");
                error.setContentText("Fiyat sıfır veya daha büyük bir sayı olmalı.");
                error.showAndWait();
                event.consume();
            }
        });

        dialog.setResultConverter(button -> {
            if (button != ButtonType.OK) return null;
            return new ProductDraft(
                    nameField.getText().trim(),
                    categoryBox.getValue(),
                    Double.parseDouble(priceField.getText().trim().replace(',', '.')),
                    availableBox.isSelected()
            );
        });

        dialog.showAndWait().ifPresent(saved -> {
            boolean savedSuccessfully;
            MenuProduct savedProduct;
            if (editing) {
                savedSuccessfully = menuStore.updateProduct(existing.id(), saved);
                savedProduct = savedSuccessfully ? existing : null;
            } else {
                savedProduct = menuStore.addProduct(saved);
                savedSuccessfully = savedProduct != null;
            }
            if (!savedSuccessfully) {
                showStoreError("Ürün kaydedilemedi.");
            } else if (selectedPhoto[0] != null
                    && !menuStore.saveProductImage(savedProduct.id(), selectedPhoto[0])) {
                showPhotoError("Ürün bilgileri kaydedildi ancak fotoğraf kaydedilemedi.");
            }
            renderProducts();
        });
    }

    private void showPhotoError(String header) {
        String message = menuStore.getLastErrorMessage();
        Alert error = new Alert(Alert.AlertType.WARNING);
        error.setTitle("Fotoğraf kaydedilemedi");
        error.setHeaderText(header);
        error.setContentText(message == null || message.isBlank()
                ? "JPG, JPEG veya PNG bir görsel seçip tekrar dene."
                : message);
        error.showAndWait();
    }

    private void confirmDelete(MenuProduct product) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Ürünü sil");
        confirmation.setHeaderText(product.name() + " silinsin mi?");
        confirmation.setContentText("Ürün ortak menüden kaldırılacak.");
        confirmation.getButtonTypes().setAll(new ButtonType("Sil"), new ButtonType("Vazgeç"));
        if (confirmation.showAndWait().filter(button -> button.getText().equals("Sil")).isPresent()) {
            if (!menuStore.removeProduct(product.id())) showStoreError("Ürün silinemedi.");
            renderProducts();
        }
    }

    private void showStoreError(String fallbackMessage) {
        String message = menuStore.getLastErrorMessage();
        Alert error = new Alert(Alert.AlertType.ERROR);
        error.setTitle("Ürün işlemi başarısız");
        error.setHeaderText(fallbackMessage);
        error.setContentText(message == null || message.isBlank() ? "Ürün dosyasını kontrol edip tekrar dene." : message);
        error.showAndWait();
    }

    private boolean isValidPrice(String value) {
        try {
            double price = Double.parseDouble(value.trim().replace(',', '.'));
            return Double.isFinite(price) && price > 0;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    private String formatPrice(double value) {
        return String.format(Locale.forLanguageTag("tr-TR"), "%.2f ₺", value);
    }
}
