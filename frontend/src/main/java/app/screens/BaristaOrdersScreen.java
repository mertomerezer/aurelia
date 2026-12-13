package app.screens;

import app.ui.HoverAnimator;
import app.ui.EmptyState;
import app.orders.OrderStore;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.input.KeyCode;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.Objects;

/** Baristanın uygulama içi siparişleri masa bazında takip edeceği ekran. */
public class BaristaOrdersScreen extends BorderPane {

    private static final String ALL = "Tümü";
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final OrderStore.Status[] STATUSES = {
            OrderStore.Status.NEW,
            OrderStore.Status.PREPARING,
            OrderStore.Status.READY,
            OrderStore.Status.DELIVERED,
            OrderStore.Status.CANCELLED
    };

    private final OrderStore orderStore;
    private final FlowPane ticketGrid = new FlowPane();
    private FlowPane filterPanel;
    private final Label newCount = new Label("0");
    private final Label preparingCount = new Label("0");
    private final Label readyCount = new Label("0");
    private String selectedFilter = ALL;
    private long[] seenItemIds = new long[0];

    public BaristaOrdersScreen(OrderStore orderStore, Runnable onBack) {
        this.orderStore = Objects.requireNonNull(orderStore, "orderStore");
        Objects.requireNonNull(onBack, "onBack");
        getStyleClass().add("barista-page");
        setPadding(new Insets(24, 32, 24, 32));

        Button backButton = new Button("‹");
        backButton.getStyleClass().add("back-button");
        backButton.setAccessibleText("Giriş ekranına dön");
        backButton.setOnAction(event -> onBack.run());

        Label brand = new Label("AURELIA ROASTERY");
        brand.getStyleClass().add("barista-brand");
        Label title = new Label("Sipariş hazırlık alanı");
        title.getStyleClass().add("barista-title");
        Label description = new Label("Ürünleri masa bazında takip et, durumlarını güncelle.");
        description.getStyleClass().add("barista-description");
        description.setWrapText(true);
        VBox heading = new VBox(10, brand, title, description);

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

        filterPanel = createFilters();
        HBox queueSummary = new HBox(10,
                createQueueCounter("Yeni", newCount, "queue-new"),
                createQueueCounter("Hazırlanıyor", preparingCount, "queue-preparing"),
                createQueueCounter("Hazır", readyCount, "queue-ready")
        );
        queueSummary.getStyleClass().add("barista-queue-summary");
        queueSummary.setAlignment(Pos.CENTER);
        ticketGrid.setHgap(18);
        ticketGrid.setVgap(18);
        ticketGrid.setAlignment(Pos.TOP_CENTER);
        ticketGrid.setPrefWrapLength(980);
        ScrollPane ticketScroll = new ScrollPane(ticketGrid);
        ticketScroll.setFitToWidth(true);
        ticketScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        ticketScroll.getStyleClass().add("barista-ticket-scroll");
        VBox.setVgrow(ticketScroll, Priority.ALWAYS);

        VBox content = new VBox(16, queueSummary, filterPanel, ticketScroll);
        content.setFillWidth(true);
        content.setMaxWidth(1280);
        VBox.setMargin(filterPanel, new Insets(10, 0, 4, 0));
        StackPane centeredContent = new StackPane(content);
        centeredContent.setAlignment(Pos.TOP_CENTER);
        setCenter(centeredContent);
        renderTickets();
    }

    private VBox createQueueCounter(String title, Label count, String style) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("queue-counter-title");
        count.getStyleClass().add("queue-counter-count");
        VBox counter = new VBox(3, titleLabel, count);
        counter.getStyleClass().addAll("queue-counter", style);
        counter.setAlignment(Pos.CENTER_LEFT);
        counter.setFocusTraversable(true);
        counter.setAccessibleText(title + " filtresini göster");
        counter.setOnMouseClicked(event -> selectFilter(title));
        counter.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) {
                selectFilter(title);
                event.consume();
            }
        });
        return counter;
    }

    private void selectFilter(String status) {
        selectedFilter = status;
        updateFilterStyles(filterPanel);
        renderTickets();
    }

    private FlowPane createFilters() {
        FlowPane filters = new FlowPane(8, 8);
        filters.setAlignment(Pos.CENTER);
        filters.getStyleClass().add("barista-filters");
        addFilter(filters, ALL);
        for (OrderStore.Status status : STATUSES) addFilter(filters, status.label());
        return filters;
    }

    private void addFilter(FlowPane filters, String label) {
        Button filter = new Button(label);
        filter.getStyleClass().add("barista-filter-button");
        if (label.equals(selectedFilter)) {
            filter.getStyleClass().add("barista-filter-active");
        }
        filter.setOnAction(event -> {
            selectedFilter = label;
            updateFilterStyles(filters);
            renderTickets();
        });
        filters.getChildren().add(filter);
    }

    private void updateFilterStyles(FlowPane filters) {
        for (Node node : filters.getChildren()) {
            node.getStyleClass().remove("barista-filter-active");
            if (node instanceof Button button && button.getText().equals(selectedFilter)) {
                button.getStyleClass().add("barista-filter-active");
            }
        }
    }

    private void renderTickets() {
        ticketGrid.getChildren().clear();
        OrderStore.TableSnapshot[] orders = orderStore.getTableOrders();
        updateQueueCounts(orders);
        OrderStore.TableSnapshot[] visibleOrders = new OrderStore.TableSnapshot[orders.length];
        int visibleCount = 0;
        for (OrderStore.TableSnapshot order : orders) {
            boolean matches = selectedFilter.equals(ALL);
            for (OrderStore.ItemSnapshot item : order.items()) {
                if (item.status().label().equals(selectedFilter)) matches = true;
            }
            if (matches) visibleOrders[visibleCount++] = order;
        }
        // Small in-place insertion sort: priority first, then older ticket time.
        for (int i = 1; i < visibleCount; i++) {
            OrderStore.TableSnapshot value = visibleOrders[i];
            int j = i - 1;
            while (j >= 0 && compareOrders(visibleOrders[j], value) > 0) {
                visibleOrders[j + 1] = visibleOrders[j];
                j--;
            }
            visibleOrders[j + 1] = value;
        }

        if (visibleCount == 0) {
            VBox empty = orders.length == 0
                    ? EmptyState.create("Kuyruk boş", "Garson siparişi gönderdiğinde burada görünecek.")
                    : EmptyState.create("Bu durumda sipariş yok", "Başka bir durum filtresi seçebilirsin.");
            empty.getStyleClass().add("barista-no-tickets");
            ticketGrid.getChildren().add(empty);
            rememberOrderItems(orders);
            return;
        }
        for (int i = 0; i < visibleCount; i++) {
            OrderStore.TableSnapshot order = visibleOrders[i];
            StackPane card = createTicketCard(order);
            if (hasUnseenItem(order)) animateNewOrder(card);
            ticketGrid.getChildren().add(card);
        }
        rememberOrderItems(orders);
    }

    private boolean hasUnseenItem(OrderStore.TableSnapshot order) {
        for (OrderStore.ItemSnapshot item : order.items()) {
            if (!containsItemId(item.id())) return true;
        }
        return false;
    }

    private boolean containsItemId(long itemId) {
        for (long seenItemId : seenItemIds) {
            if (seenItemId == itemId) return true;
        }
        return false;
    }

    private void rememberOrderItems(OrderStore.TableSnapshot[] orders) {
        int itemCount = 0;
        for (OrderStore.TableSnapshot order : orders) itemCount += order.items().length;
        long[] updatedIds = new long[seenItemIds.length + itemCount];
        int count = 0;
        for (long seenItemId : seenItemIds) updatedIds[count++] = seenItemId;
        for (OrderStore.TableSnapshot order : orders) {
            for (OrderStore.ItemSnapshot item : order.items()) {
                boolean alreadyRemembered = false;
                for (int index = 0; index < count; index++) {
                    if (updatedIds[index] == item.id()) {
                        alreadyRemembered = true;
                        break;
                    }
                }
                if (!alreadyRemembered) updatedIds[count++] = item.id();
            }
        }
        seenItemIds = new long[count];
        for (int index = 0; index < count; index++) seenItemIds[index] = updatedIds[index];
    }

    private void animateNewOrder(StackPane card) {
        FadeTransition fade = new FadeTransition(javafx.util.Duration.millis(240), card);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();
        ScaleTransition scale = new ScaleTransition(javafx.util.Duration.millis(240), card);
        scale.setFromX(0.96);
        scale.setFromY(0.96);
        scale.setToX(1.0);
        scale.setToY(1.0);
        scale.play();
    }

    private int orderPriority(OrderStore.TableSnapshot order) {
        int priority = Integer.MAX_VALUE;
        for (OrderStore.ItemSnapshot item : order.items()) {
            if (selectedFilter.equals(ALL) || item.status().label().equals(selectedFilter)) {
                int itemPriority = switch (item.status()) {
                    case NEW -> 0; case PREPARING -> 1; case READY -> 2;
                    case DELIVERED -> 3; case CANCELLED -> 4;
                };
                if (itemPriority < priority) priority = itemPriority;
            }
        }
        return priority;
    }

    private int compareOrders(OrderStore.TableSnapshot left, OrderStore.TableSnapshot right) {
        int priorityComparison = Integer.compare(orderPriority(left), orderPriority(right));
        return priorityComparison != 0 ? priorityComparison : left.lastOrderAt().compareTo(right.lastOrderAt());
    }

    private void updateQueueCounts(OrderStore.TableSnapshot[] orders) {
        newCount.setText(Integer.toString(countUnits(orders, OrderStore.Status.NEW)));
        preparingCount.setText(Integer.toString(countUnits(orders, OrderStore.Status.PREPARING)));
        readyCount.setText(Integer.toString(countUnits(orders, OrderStore.Status.READY)));
    }

    private int countUnits(OrderStore.TableSnapshot[] orders, OrderStore.Status status) {
        int count = 0;
        for (OrderStore.TableSnapshot order : orders) {
            for (OrderStore.ItemSnapshot item : order.items()) {
                if (item.status() == status) count += item.quantity();
            }
        }
        return count;
    }

    private StackPane createTicketCard(OrderStore.TableSnapshot order) {
        Label ticketType = new Label("MASA FİŞİ");
        ticketType.getStyleClass().add("ticket-order-number");
        Label time = new Label(order.lastOrderAt().format(TIME_FORMAT));
        time.getStyleClass().add("ticket-time");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox orderMeta = new HBox(ticketType, spacer, time);
        orderMeta.setAlignment(Pos.CENTER_LEFT);

        Label table = new Label("Masa " + order.tableNumber());
        table.getStyleClass().add("ticket-table-number");
        Region divider = new Region();
        divider.getStyleClass().add("ticket-divider");

        VBox items = new VBox(10);
        for (OrderStore.ItemSnapshot item : order.items()) {
            if (selectedFilter.equals(ALL) || item.status().label().equals(selectedFilter)) {
                items.getChildren().add(createOrderLine(order.tableNumber(), item));
            }
        }

        VBox paper = new VBox(14, orderMeta, table, divider, items);
        paper.setPadding(new Insets(22, 18, 18, 18));
        paper.getStyleClass().add("ticket-paper");
        paper.setPrefWidth(330);
        paper.setMinWidth(300);

        Label pin = new Label("●");
        pin.getStyleClass().add("ticket-pin");
        StackPane card = new StackPane(paper, pin);
        card.getStyleClass().add("ticket-card");
        HoverAnimator.install(card, 1.015);
        StackPane.setAlignment(pin, Pos.TOP_CENTER);
        pin.setTranslateY(-9);
        return card;
    }

    private VBox createOrderLine(int tableNumber, OrderStore.ItemSnapshot item) {
        Label status = new Label(item.status().label());
        status.getStyleClass().addAll("ticket-status", statusStyle(item.status()));

        Label itemName = new Label(item.quantity() + " × " + item.productName());
        itemName.getStyleClass().add("ticket-item-name");
        itemName.setWrapText(true);
        HBox.setHgrow(itemName, Priority.ALWAYS);

        Button advance = new Button("›");
        advance.getStyleClass().addAll("ticket-item-advance", statusStyle(item.status()));
        HoverAnimator.install(advance, 1.08);
        advance.setAccessibleText("Durumu ilerlet: " + item.productName());
        advance.setDisable(item.status() == OrderStore.Status.READY
                || item.status() == OrderStore.Status.DELIVERED
                || item.status() == OrderStore.Status.CANCELLED);
        advance.setOnAction(event -> {
            orderStore.advanceItem(tableNumber, item.id());
            renderTickets();
        });

        Button cancel = new Button("×");
        cancel.getStyleClass().add("ticket-item-cancel");
        HoverAnimator.install(cancel, 1.08);
        cancel.setAccessibleText("Siparişi iptal et: " + item.productName());
        cancel.setDisable(item.status() == OrderStore.Status.DELIVERED
                || item.status() == OrderStore.Status.CANCELLED);
        cancel.setOnAction(event -> {
            confirmCancellation(tableNumber, item);
        });

        HBox itemSummary = new HBox(7, status, itemName);
        itemSummary.setAlignment(Pos.CENTER_LEFT);
        itemSummary.setMaxWidth(Double.MAX_VALUE);

        HBox actions = new HBox(5, advance, cancel);
        actions.setAlignment(Pos.CENTER_RIGHT);

        VBox row = new VBox(5, itemSummary, actions);
        row.setFillWidth(true);
        row.getStyleClass().add("ticket-item-row");
        return row;
    }

    private void confirmCancellation(int tableNumber, OrderStore.ItemSnapshot item) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Siparişi iptal et");
        confirmation.setHeaderText(item.quantity() + " × " + item.productName() + " iptal edilsin mi?");
        confirmation.setContentText("Bu ürün iptal durumuna alınacak ve hesap toplamından düşecek.");
        ButtonType cancelOrderButton = new ButtonType("Siparişi iptal et");
        ButtonType keepOrderButton = new ButtonType("Vazgeç");
        confirmation.getButtonTypes().setAll(cancelOrderButton, keepOrderButton);

        if (confirmation.showAndWait().filter(cancelOrderButton::equals).isPresent()) {
            orderStore.cancelItem(tableNumber, item.id());
            renderTickets();
        }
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
}
