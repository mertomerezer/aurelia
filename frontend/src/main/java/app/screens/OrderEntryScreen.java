package app.screens;

import app.orders.OrderStore;
import app.menu.MenuStore;
import app.menu.MenuStore.MenuProduct;
import app.ui.EmptyState;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.geometry.Rectangle2D;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Line;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Platform;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import service.PaymentResult;


public class OrderEntryScreen extends BorderPane {

    private final int tableNumber;
    private final boolean occupiedTable;
    private final OrderStore orderStore;
    private final MenuStore menuStore;
    private final Supplier<PaymentResult> onPaymentRequested;
    private final BooleanSupplier onTableReleaseRequested;
    private final Runnable onBack;
    private final FlowPane productGrid = new FlowPane();
    private final VBox accountItems = new VBox(8);
    private final VBox cartItems = new VBox(10);
    private final Label totalLabel = new Label();
    private final Label accountTotalLabel = new Label();
    private final Label activeCategoryLabel = new Label("Tümü");
    private final Label productCountLabel = new Label("0 ürün");
    private final Label cartFeedbackLabel = new Label();
    private final TextField productSearch = new TextField();
    private final Button paymentButton = new Button("Ödeme Al");
    private final Button releaseTableButton = new Button("Masayı boş hale getir");
    private boolean paymentReceived;
    private ScrollPane accountScroll;
    private ScrollPane cartScroll;
    private CartNode cartHead;
    private int cartSize;
    private PauseTransition feedbackPause;
    private FadeTransition feedbackFade;

    private static final class CartNode {
        private final MenuProduct product;
        private int quantity;
        private CartNode next;
        private CartNode(MenuProduct product, int quantity) { this.product = product; this.quantity = quantity; }
    }

    public OrderEntryScreen(
            int tableNumber,
            boolean occupiedTable,
            OrderStore orderStore,
            MenuStore menuStore,
            Supplier<PaymentResult> onPaymentRequested,
            BooleanSupplier onTableReleaseRequested,
            Runnable onBack
    ) {
        this.tableNumber = tableNumber;
        this.occupiedTable = occupiedTable;
        this.orderStore = orderStore;
        this.menuStore = menuStore;
        this.onPaymentRequested = java.util.Objects.requireNonNull(onPaymentRequested, "onPaymentRequested");
        this.onTableReleaseRequested = java.util.Objects.requireNonNull(onTableReleaseRequested, "onTableReleaseRequested");
        this.onBack = java.util.Objects.requireNonNull(onBack, "onBack");

        getStyleClass().add("order-page");
        setPadding(new Insets(24, 32, 24, 32));

        setTop(createHeader());
        setCenter(createContent());
        renderProducts();
        renderCart();
        addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                handleEscapeKey();
                event.consume();
            } else if (event.isControlDown() && event.getCode() == KeyCode.F) {
                productSearch.requestFocus();
                event.consume();
            }
        });
        Platform.runLater(productSearch::requestFocus);
    }

    private HBox createHeader() {
        Button backButton = new Button("‹");
        backButton.getStyleClass().add("back-button");
        backButton.setAccessibleText("Masa listesine dön");
        backButton.setOnAction(event -> onBack.run());

        String orderAction = getExistingItems().length > 0
                ? "Ek sipariş"
                : "Yeni sipariş";
        Label tableInfo = new Label("Masa " + tableNumber + "  ·  " + orderAction);
        tableInfo.getStyleClass().add("order-table-info");

        Label brand = new Label("AURELIA ROASTERY");
        brand.getStyleClass().add("order-brand");
        VBox heading = new VBox(4, brand, tableInfo);
        HBox header = new HBox(18, backButton, heading);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 0, 22, 0));
        header.setMaxWidth(1280);
        return header;
    }

    private HBox createContent() {
        Label menuTitle = new Label("Menü");
        menuTitle.getStyleClass().add("order-section-title");
        activeCategoryLabel.getStyleClass().add("order-section-subtitle");
        productSearch.setPromptText("Ürün ara...");
        productSearch.setAccessibleText("Menü ürünlerinde ara");
        productSearch.getStyleClass().add("product-search");
        productSearch.textProperty().addListener((observable, oldValue, newValue) -> renderProducts());
        productSearch.setOnAction(event -> focusFirstProductButton());
        productCountLabel.getStyleClass().add("product-count-label");

        FlowPane categories = new FlowPane(8, 8,
                categoryButton("Tümü"),
                categoryButton("Sıcak içecek"),
                categoryButton("Soğuk içecek"),
                categoryButton("Tatlı"),
                categoryButton("Atıştırmalıklar")
        );

        productGrid.setHgap(12);
        productGrid.setVgap(12);
        productGrid.setPrefWrapLength(570);
        productGrid.setAlignment(Pos.TOP_LEFT);
        productGrid.setPadding(new Insets(10));

        ScrollPane menuScroll = new ScrollPane(productGrid);
        menuScroll.setFitToWidth(true);
        menuScroll.getStyleClass().add("order-menu-scroll");
        VBox menuPanel = new VBox(12, menuTitle, activeCategoryLabel, productCountLabel,
                productSearch, categories, menuScroll);
        menuPanel.getStyleClass().add("order-menu-panel");
        HBox.setHgrow(menuPanel, Priority.ALWAYS);

        VBox summaryPanel = createSummaryPanel();
        summaryPanel.setPrefWidth(330);
        summaryPanel.setMinWidth(300);

        HBox content = new HBox(20, menuPanel, summaryPanel);
        HBox.setHgrow(menuPanel, Priority.ALWAYS);
        content.setMaxWidth(1280);
        return content;
    }

    private Button categoryButton(String category) {
        Button button = new Button(category);
        button.getStyleClass().add("category-button");
        button.setAccessibleText(category + " kategorisindeki ürünleri göster");
        if (category.equals("Tümü")) {
            button.getStyleClass().add("category-button-active");
        }
        button.setOnAction(event -> {
            activeCategoryLabel.setText(category);
            for (javafx.scene.Node node : button.getParent().getChildrenUnmodifiable()) {
                node.getStyleClass().remove("category-button-active");
            }
            button.getStyleClass().add("category-button-active");
            renderProducts();
        });
        return button;
    }

    private void focusFirstProductButton() {
        if (productGrid.getChildren().isEmpty()) return;
        javafx.scene.Node first = productGrid.getChildren().get(0);
        if (first instanceof VBox card && card.getStyleClass().contains("product-card")) {
            javafx.scene.Node last = card.getChildren().get(card.getChildren().size() - 1);
            if (last instanceof Button addButton) addButton.requestFocus();
        }
    }

    private void handleEscapeKey() {
        if (!productSearch.getText().isBlank()) {
            productSearch.clear();
            return;
        }
        if (cartHead == null) {
            onBack.run();
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Sipariş taslağı");
        confirmation.setHeaderText("Sepette gönderilmemiş ürünler var.");
        confirmation.setContentText("Geri dönersen sepet silinecek.");
        ButtonType discard = new ButtonType("Sepeti sil ve geri dön");
        ButtonType keepEditing = new ButtonType("Siparişe devam et",
                javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmation.getButtonTypes().setAll(discard, keepEditing);
        if (confirmation.showAndWait().filter(discard::equals).isPresent()) onBack.run();
    }

    private VBox createSummaryPanel() {
        Label title = new Label("Sipariş özeti");
        title.getStyleClass().add("order-section-title");

        Label table = new Label("Masa " + tableNumber);
        table.getStyleClass().add("order-section-subtitle");

        Label accountItemsTitle = new Label("Önceki siparişler");
        accountItemsTitle.getStyleClass().add("account-list-title");
        accountItems.setFillWidth(true);
        accountScroll = new ScrollPane(accountItems);
        accountScroll.setFitToWidth(true);
        accountScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        accountScroll.setMinHeight(40);
        accountScroll.setPrefViewportHeight(100);
        accountScroll.setMaxHeight(140);
        accountScroll.getStyleClass().add("cart-scroll");

        Label newCartTitle = new Label("Yeni sepet");
        newCartTitle.getStyleClass().add("account-list-title");
        cartFeedbackLabel.getStyleClass().add("order-feedback-message");
        cartFeedbackLabel.setWrapText(true);
        cartFeedbackLabel.setVisible(false);
        cartFeedbackLabel.setManaged(false);
        cartItems.setFillWidth(true);
        cartScroll = new ScrollPane(cartItems);
        cartScroll.setFitToWidth(true);
        cartScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        cartScroll.setMinHeight(100);
        cartScroll.setPrefViewportHeight(120);
        cartScroll.setMaxHeight(180);
        cartScroll.getStyleClass().add("cart-scroll");
        VBox.setVgrow(cartScroll, Priority.ALWAYS);

        HBox totalRow = new HBox();
        Label totalCaption = new Label("Toplam");
        totalCaption.getStyleClass().add("order-total-caption");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        totalLabel.getStyleClass().add("order-total");
        totalRow.getChildren().addAll(totalCaption, spacer, totalLabel);

        Button submitButton = new Button("Siparişi gönder");
        submitButton.getStyleClass().addAll("primary-button", "order-submit-button");
        submitButton.setMaxWidth(Double.MAX_VALUE);
        submitButton.setOnAction(event -> submitOrder());

        Region accountDivider = new Region();
        accountDivider.getStyleClass().add("account-divider");
        Label accountTitle = new Label("Masadaki açık hesap");
        accountTitle.getStyleClass().add("order-section-subtitle");
        accountTotalLabel.getStyleClass().add("account-total");

        paymentButton.getStyleClass().addAll("primary-button", "payment-button");
        paymentButton.setMaxWidth(Double.MAX_VALUE);
        paymentButton.setOnAction(event -> confirmPayment());
        paymentButton.setDisable(true);
        releaseTableButton.getStyleClass().add("secondary-button");
        releaseTableButton.getStyleClass().add("table-release-button");
        releaseTableButton.setMaxWidth(Double.MAX_VALUE);
        releaseTableButton.setDisable(true);
        releaseTableButton.setOnAction(event -> releaseTable());

        VBox summary = new VBox(
                12, title, table, accountItemsTitle, accountScroll, newCartTitle,
                cartFeedbackLabel, cartScroll, totalRow, submitButton,
                accountDivider, accountTitle, accountTotalLabel, paymentButton, releaseTableButton
        );
        summary.setPadding(new Insets(22));
        summary.getStyleClass().add("order-summary-panel");
        return summary;
    }

    private VBox createProductCard(MenuProduct product) {
        StackPane imageFrame = new StackPane();
        imageFrame.getStyleClass().add("product-image-frame");
        imageFrame.setMinSize(168, 168);
        imageFrame.setPrefSize(168, 168);
        imageFrame.setMaxSize(168, 168);

        Label imagePlaceholder = new Label("Görsel eklenmemiş");
        imagePlaceholder.getStyleClass().add("product-image-placeholder");
        imageFrame.getChildren().add(imagePlaceholder);

        String imageUri = menuStore.getProductImageUri(product.id());
        if (imageUri != null) {
            Image image = new Image(imageUri, 360, 360, true, true, true);
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(168);
            imageView.setFitHeight(168);
            imageView.setPreserveRatio(false);
            imageView.setSmooth(true);
            imageView.setCache(true);
            Rectangle imageClip = new Rectangle(168, 168);
            imageClip.setArcWidth(18);
            imageClip.setArcHeight(18);
            imageView.setClip(imageClip);
            imageFrame.getChildren().add(imageView);
            image.errorProperty().addListener((observable, oldValue, hasError) -> {
                if (hasError) {
                    imageFrame.getChildren().remove(imageView);
                }
            });
            image.progressProperty().addListener((observable, oldValue, progress) -> {
                if (progress.doubleValue() >= 1.0 && !image.isError()) {
                    showLoadedImage(image, imageView, imagePlaceholder);
                }
            });
            if (image.getProgress() >= 1.0 && !image.isError()) {
                showLoadedImage(image, imageView, imagePlaceholder);
            }
        }

        Label category = new Label(product.category());
        category.getStyleClass().add("product-category");

        Label name = new Label(product.name());
        name.getStyleClass().add("product-name");
        name.setWrapText(true);
        name.setMinHeight(42);
        name.setPrefHeight(56);
        name.setMaxHeight(56);

        Label price = new Label(formatPrice(product.price()));
        price.getStyleClass().add("product-price");

        Button addButton = new Button("+ Ekle");
        addButton.getStyleClass().add("secondary-button");
        addButton.setAccessibleText("Sepete ekle: " + product.name());
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setOnAction(event -> {
            setCartQuantity(product, cartQuantity(product) + 1);
            renderCart();
            showCartFeedback(product.name() + " sepete eklendi.", true);
        });

        VBox card = new VBox(8, imageFrame, category, name, price, addButton);
        card.setPadding(new Insets(16));
        card.setPrefSize(200, 390);
        card.getStyleClass().add("product-card");
        return card;
    }

    private Rectangle2D squareViewport(Image image) {
        double size = Math.min(image.getWidth(), image.getHeight());
        double x = (image.getWidth() - size) / 2.0;
        double y = (image.getHeight() - size) / 2.0;
        return new Rectangle2D(x, y, size, size);
    }

    private void showLoadedImage(Image image, ImageView imageView, Label placeholder) {
        imageView.setViewport(squareViewport(image));
        imageView.setVisible(true);
        placeholder.setVisible(false);
    }

    private void renderProducts() {
        productGrid.getChildren().clear();
        String selectedCategory = activeCategoryLabel.getText();
        String searchTerm = productSearch.getText() == null
                ? ""
                : productSearch.getText().trim().toLowerCase(java.util.Locale.forLanguageTag("tr-TR"));
        int visibleProductCount = 0;
        for (MenuProduct product : menuStore.getAvailableProducts()) {
            boolean categoryMatches = selectedCategory.equals("Tümü") || product.category().equals(selectedCategory);
            boolean searchMatches = searchTerm.isEmpty()
                    || product.name().toLowerCase(java.util.Locale.forLanguageTag("tr-TR")).contains(searchTerm)
                    || product.category().toLowerCase(java.util.Locale.forLanguageTag("tr-TR")).contains(searchTerm);
            if (categoryMatches && searchMatches) {
                productGrid.getChildren().add(createProductCard(product));
                visibleProductCount++;
            }
        }
        productCountLabel.setText(visibleProductCount + " ürün");
        if (productGrid.getChildren().isEmpty()) {
            productGrid.getChildren().add(EmptyState.create(
                    "Sonuç bulunamadı", "Başka bir ürün adı veya kategori deneyebilirsin."));
        }
    }

    private void renderCart() {
        cartItems.getChildren().clear();
        if (cartFeedbackLabel.isManaged()) cartItems.getChildren().add(cartFeedbackLabel);
        if (cartHead == null) {
            cartItems.getChildren().add(EmptyState.create(
                    "Sepet boş", "Menüden ürün seçip sepete ekleyebilirsin."));
        } else {
            CartNode node = cartHead;
            while (node != null) {
                cartItems.getChildren().add(createCartRow(node.product, node.quantity));
                node = node.next;
            }
        }

        double total = 0;
        CartNode node = cartHead;
        while (node != null) {
            total += node.product.price() * node.quantity;
            node = node.next;
        }
        totalLabel.setText(formatPrice(total));
        renderAccountItems();
        updateAccountTotal();
    }

    private void showCartFeedback(String message, boolean success) {
        if (feedbackPause != null) feedbackPause.stop();
        if (feedbackFade != null) feedbackFade.stop();
        cartFeedbackLabel.getStyleClass().removeAll("feedback-success", "feedback-error");
        cartFeedbackLabel.getStyleClass().add(success ? "feedback-success" : "feedback-error");
        cartFeedbackLabel.setText(message);
        cartFeedbackLabel.setOpacity(1.0);
        cartFeedbackLabel.setVisible(true);
        cartFeedbackLabel.setManaged(true);
        cartItems.getChildren().remove(cartFeedbackLabel);
        cartItems.getChildren().add(0, cartFeedbackLabel);
        cartScroll.setVvalue(0.0);

        feedbackPause = new PauseTransition(javafx.util.Duration.seconds(1.8));
        feedbackPause.setOnFinished(event -> {
            feedbackFade = new FadeTransition(javafx.util.Duration.millis(250), cartFeedbackLabel);
            feedbackFade.setToValue(0.0);
            feedbackFade.setOnFinished(fadeEvent -> {
                cartItems.getChildren().remove(cartFeedbackLabel);
                cartFeedbackLabel.setVisible(false);
                cartFeedbackLabel.setManaged(false);
                cartFeedbackLabel.setOpacity(1.0);
            });
            feedbackFade.play();
        });
        feedbackPause.play();
    }

    private void renderAccountItems() {
        accountItems.getChildren().clear();
        int itemCount = 0;
        for (OrderStore.TableSnapshot tableOrder : orderStore.getTableOrders()) {
            if (tableOrder.tableNumber() == tableNumber) {
                for (OrderStore.ItemSnapshot item : tableOrder.items()) {
                    accountItems.getChildren().add(createAccountItemRow(item));
                    itemCount++;
                }
            }
        }
        if (itemCount == 0) {
            accountItems.getChildren().add(EmptyState.create(
                    "Henüz sipariş yok", "Gönderilen siparişler burada görünecek."));
        }
    }

    private HBox createAccountItemRow(OrderStore.ItemSnapshot item) {
            Label name = new Label(item.quantity() + " × " + item.productName());
            name.getStyleClass().add("cart-item-name");
            name.setWrapText(true);
            Label status = new Label(item.status().label());
            status.getStyleClass().addAll("ticket-status", statusStyle(item.status()));
            Label price = new Label(formatPrice(item.quantity() * item.unitPrice()));
            price.getStyleClass().add("cart-item-price");

            StackPane nameWithStrike = new StackPane(name);
            nameWithStrike.setAlignment(Pos.CENTER_LEFT);
            if (item.status() == OrderStore.Status.CANCELLED) {
                Line nameStrike = new Line();
                nameStrike.endXProperty().bind(name.widthProperty());
                nameStrike.startYProperty().bind(name.heightProperty().divide(2));
                nameStrike.endYProperty().bind(name.heightProperty().divide(2));
                nameStrike.getStyleClass().add("cancelled-order-strike");
                nameWithStrike.getChildren().add(nameStrike);
            }
            HBox itemHeader = new HBox(7, nameWithStrike, status);
            itemHeader.setAlignment(Pos.CENTER_LEFT);
            HBox.setHgrow(nameWithStrike, Priority.ALWAYS);
            if (item.status() == OrderStore.Status.CANCELLED) {
                name.getStyleClass().add("cancelled-order-text");
                price.getStyleClass().add("cancelled-order-text");
            }
            StackPane priceWithStrike = new StackPane(price);
            priceWithStrike.setAlignment(Pos.CENTER_RIGHT);
            if (item.status() == OrderStore.Status.CANCELLED) {
                Line priceStrike = new Line();
                priceStrike.endXProperty().bind(price.widthProperty());
                priceStrike.startYProperty().bind(price.heightProperty().divide(2));
                priceStrike.endYProperty().bind(price.heightProperty().divide(2));
                priceStrike.getStyleClass().add("cancelled-order-strike");
                priceWithStrike.getChildren().add(priceStrike);
            }
            HBox row = new HBox(itemHeader, priceWithStrike);
            HBox.setHgrow(itemHeader, Priority.ALWAYS);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("cart-item-row");
            if (item.status() == OrderStore.Status.CANCELLED) {
                row.getStyleClass().add("cancelled-order-row");
            }
            return row;
    }

    private HBox createCartRow(MenuProduct product, int quantity) {
        Label itemName = new Label(product.name());
        itemName.getStyleClass().add("cart-item-name");
        itemName.setWrapText(true);
        itemName.setMaxWidth(180);
        Label linePrice = new Label(formatPrice(product.price() * quantity));
        linePrice.getStyleClass().add("cart-item-price");

        Button minusButton = new Button("−");
        minusButton.getStyleClass().add("quantity-button");
        minusButton.setAccessibleText(product.name() + " miktarını azalt");
        minusButton.setOnAction(event -> {
            if (quantity <= 1) {
                setCartQuantity(product, 0);
            } else {
                setCartQuantity(product, quantity - 1);
            }
            renderCart();
        });

        Label quantityLabel = new Label(Integer.toString(quantity));
        quantityLabel.getStyleClass().add("cart-quantity");
        Button plusButton = new Button("+");
        plusButton.getStyleClass().add("quantity-button");
        plusButton.setAccessibleText(product.name() + " miktarını artır");
        plusButton.setOnAction(event -> {
            setCartQuantity(product, quantity + 1);
            renderCart();
        });

        VBox itemInfo = new VBox(4, itemName, linePrice);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox quantities = new HBox(6, minusButton, quantityLabel, plusButton);
        quantities.setAlignment(Pos.CENTER);
        HBox row = new HBox(8, itemInfo, spacer, quantities);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("cart-item-row");
        return row;
    }

    private void submitOrder() {
        if (cartHead == null) {
            return;
        }

        OrderStore.ProductEntry[] submittedItems = new OrderStore.ProductEntry[cartSize];
        int productIndex = 0;
        CartNode cartNode = cartHead;
        while (cartNode != null) {
            submittedItems[productIndex++] = new OrderStore.ProductEntry(
                    cartNode.product.id(), cartNode.product.name(), cartNode.quantity, cartNode.product.price());
            cartNode = cartNode.next;
        }
        if (!orderStore.submitOrder(tableNumber, submittedItems)) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Sipariş kaydedilemedi");
            error.setHeaderText("Sipariş mutfak kuyruğuna eklenemedi.");
            error.setContentText("Sipariş dosyasını kontrol edip tekrar dene.");
            error.showAndWait();
            return;
        }
        int productLineCount = cartSize;
        cartHead = null;
        cartSize = 0;
        renderCart();
        showCartFeedback("Masa " + tableNumber + " için " + productLineCount
                + " ürün satırı barista kuyruğuna gönderildi.", true);
    }

    private void updateAccountTotal() {
        OrderStore.ItemSnapshot[] existingItems = getExistingItems();
        double previousOrderTotal = totalOfNonCancelled(existingItems);
        double newCartTotal = cartTotal();
        double accountTotal = previousOrderTotal + newCartTotal;
        boolean allExistingItemsDelivered = areAllItemsClosed(existingItems);
        accountTotalLabel.setText(formatPrice(accountTotal));
        paymentButton.setDisable(!occupiedTable || accountTotal <= 0 || cartHead != null
                || !allExistingItemsDelivered || paymentReceived);
        boolean noOrdersOnTable = existingItems.length == 0 && cartHead == null;
        releaseTableButton.setDisable(!paymentReceived && !(occupiedTable && noOrdersOnTable));
    }

    private String statusStyle(OrderStore.Status status) {
        return switch (status) {
            case NEW -> "ticket-new";
            case PREPARING -> "ticket-preparing";
            case READY -> "ticket-ready";
            case DELIVERED -> "ticket-delivered";
            case CANCELLED -> "ticket-cancelled";
        };
    }

    private OrderStore.ItemSnapshot[] getExistingItems() {
        int itemCount = 0;
        for (OrderStore.TableSnapshot order : orderStore.getTableOrders()) {
            if (order.tableNumber() != tableNumber) continue;
            itemCount += order.items().length;
        }
        OrderStore.ItemSnapshot[] items = new OrderStore.ItemSnapshot[itemCount];
        int itemIndex = 0;
        for (OrderStore.TableSnapshot order : orderStore.getTableOrders()) {
            if (order.tableNumber() != tableNumber) continue;
            for (OrderStore.ItemSnapshot item : order.items()) items[itemIndex++] = item;
        }
        return items;
    }

    private double totalOfNonCancelled(OrderStore.ItemSnapshot[] items) {
        double total = 0;
        for (OrderStore.ItemSnapshot item : items) {
            if (item.status() != OrderStore.Status.CANCELLED) {
                total += item.unitPrice() * item.quantity();
            }
        }
        return total;
    }

    private boolean areAllItemsClosed(OrderStore.ItemSnapshot[] items) {
        for (OrderStore.ItemSnapshot item : items) {
            if (item.status() != OrderStore.Status.DELIVERED
                    && item.status() != OrderStore.Status.CANCELLED) return false;
        }
        return true;
    }

    private int cartQuantity(MenuProduct product) {
        CartNode node = cartHead;
        while (node != null) {
            if (node.product.id() == product.id()) return node.quantity;
            node = node.next;
        }
        return 0;
    }

    private void setCartQuantity(MenuProduct product, int quantity) {
        CartNode previous = null;
        CartNode node = cartHead;
        while (node != null && node.product.id() != product.id()) {
            previous = node;
            node = node.next;
        }
        if (node != null) {
            if (quantity > 0) node.quantity = quantity;
            else {
                if (previous == null) cartHead = node.next;
                else previous.next = node.next;
                cartSize--;
            }
        } else if (quantity > 0) {
            CartNode added = new CartNode(product, quantity);
            if (cartHead == null) cartHead = added;
            else {
                CartNode tail = cartHead;
                while (tail.next != null) tail = tail.next;
                tail.next = added;
            }
            cartSize++;
        }
    }

    private double cartTotal() {
        double total = 0;
        CartNode node = cartHead;
        while (node != null) {
            total += node.product.price() * node.quantity;
            node = node.next;
        }
        return total;
    }

    private void confirmPayment() {
        OrderStore.ItemSnapshot[] existingItems = getExistingItems();
        double accountTotal = totalOfNonCancelled(existingItems);
        accountTotal += cartTotal();
        boolean allExistingItemsDelivered = areAllItemsClosed(existingItems);
        if (accountTotal <= 0 || cartHead != null || !allExistingItemsDelivered) {
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Ödeme al");
        confirmation.setHeaderText("Masa " + tableNumber + " hesabı: " + formatPrice(accountTotal));
        VBox paymentSummary = new VBox(8);
        paymentSummary.setPadding(new Insets(8, 0, 4, 0));
        Label summaryHeading = new Label("Hesap dökümü");
        summaryHeading.getStyleClass().add("account-list-title");
        paymentSummary.getChildren().add(summaryHeading);

        for (OrderStore.ItemSnapshot item : existingItems) {
            Label product = new Label(item.quantity() + " × " + item.productName());
            product.setWrapText(true);
            HBox.setHgrow(product, Priority.ALWAYS);
            Label status = new Label(item.status().label());
            status.getStyleClass().addAll("ticket-status", statusStyle(item.status()));
            Label lineTotal = new Label(item.status() == OrderStore.Status.CANCELLED
                    ? "İptal"
                    : formatPrice(item.quantity() * item.unitPrice()));
            lineTotal.getStyleClass().add("cart-item-price");
            HBox detailRow = new HBox(8, product, status, lineTotal);
            detailRow.setAlignment(Pos.CENTER_LEFT);
            paymentSummary.getChildren().add(detailRow);
        }

        Region divider = new Region();
        divider.getStyleClass().add("account-divider");
        Label paymentInstruction = new Label("Ödeme onayından sonra masayı ayrı olarak boşaltabilirsin.");
        paymentInstruction.getStyleClass().add("order-empty-cart");
        paymentSummary.getChildren().addAll(divider, paymentInstruction);
        ScrollPane detailsScroll = new ScrollPane(paymentSummary);
        detailsScroll.setFitToWidth(true);
        detailsScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        detailsScroll.setPrefViewportHeight(Math.min(260, Math.max(100, existingItems.length * 42)));
        detailsScroll.getStyleClass().add("cart-scroll");
        confirmation.getDialogPane().setContent(detailsScroll);
        ButtonType confirmButton = new ButtonType("Ödemeyi aldım");
        ButtonType cancelButton = new ButtonType("Vazgeç", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);
        confirmation.getButtonTypes().setAll(confirmButton, cancelButton);

        if (confirmation.showAndWait().filter(confirmButton::equals).isPresent()) {
            PaymentResult paymentResult = onPaymentRequested.get();
            if (paymentResult != null && paymentResult.isSuccessful()) {
                paymentReceived = true;
                updateAccountTotal();
                Alert success = new Alert(Alert.AlertType.INFORMATION);
                success.setTitle("Ödeme alındı");
                success.setHeaderText("Ödeme alındı.");
                success.setContentText(paymentResult.getMessage()
                        + " Masayı boşaltmak için aşağıdaki ‘Masayı boş hale getir’ butonuna bas.");
                success.showAndWait();
            } else {
                Alert error = new Alert(Alert.AlertType.ERROR);
                error.setTitle("Ödeme alınamadı");
                error.setHeaderText("Ödeme işlemi tamamlanamadı.");
                error.setContentText(paymentResult == null
                        ? "Ödeme servisi sonuç döndürmedi."
                        : paymentResult.getMessage());
                error.showAndWait();
            }
        }
    }

    private void releaseTable() {
        boolean noOrdersOnTable = getExistingItems().length == 0 && cartHead == null;
        if (!paymentReceived && !(occupiedTable && noOrdersOnTable)) return;
        if (onTableReleaseRequested.getAsBoolean()) {
            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setTitle("Masa boşaltıldı");
            success.setHeaderText("Masa " + tableNumber + " boş duruma alındı.");
            success.showAndWait();
            onBack.run();
        } else {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Masa boşaltılamadı");
            error.setHeaderText("Masa durumu kaydedilemedi.");
            error.setContentText("Lütfen tekrar dene.");
            error.showAndWait();
        }
    }

    private String formatPrice(double price) {
        return String.format(java.util.Locale.forLanguageTag("tr-TR"), "%.2f ₺", price);
    }
}
