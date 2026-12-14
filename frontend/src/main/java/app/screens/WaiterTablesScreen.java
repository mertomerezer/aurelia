package app.screens;

import app.orders.OrderStore;
import app.ui.EmptyState;
import app.ui.HoverAnimator;
import app.ui.EscapeBackHandler;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.Group;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import model.CafeTable;
import service.TableService;

import java.io.IOException;
import java.util.Objects;
import java.util.function.IntConsumer;

public class WaiterTablesScreen extends VBox {

    private final TableService tableService;
    private final OrderStore orderStore;
    private final String tableFilePath;
    private final IntConsumer onOrderRequested;
    private final FlowPane tableGrid = new FlowPane();
    private final VBox selectedTablePanel = new VBox(12);
    private final Label selectedTableName = new Label();
    private final Label selectedTableStatus = new Label();
    private final Label actionMessage = new Label();
    private final VBox tableOrdersSection = new VBox(6);
    private final VBox tableOrdersList = new VBox(8);
    private final ScrollPane tableOrdersScroll = new ScrollPane(tableOrdersList);
    private final Button changeStatusButton = new Button();
    private final Button orderButton = new Button("Sipariş ekranına geç");
    private int selectedTableNumber = -1;
    private int animatedTableNumber = -1;

    public WaiterTablesScreen(
            TableService tableService,
            OrderStore orderStore,
            String tableFilePath,
            Runnable onBack,
            IntConsumer onOrderRequested
    ) {
        this.tableService = Objects.requireNonNull(tableService, "tableService");
        this.orderStore = Objects.requireNonNull(orderStore, "orderStore");
        this.tableFilePath = Objects.requireNonNull(tableFilePath, "tableFilePath");
        this.onOrderRequested = Objects.requireNonNull(onOrderRequested, "onOrderRequested");
        Objects.requireNonNull(onBack, "onBack");

        EscapeBackHandler.install(this, onBack);
        getStyleClass().add("tables-page");
        setSpacing(16);
        setPadding(new Insets(24, 32, 24, 32));

        Label brand = new Label("AURELIA ROASTERY");
        brand.getStyleClass().add("tables-brand");
        Label description = new Label("Masa seçerek sipariş giriniz.");
        description.getStyleClass().add("tables-description");
        description.setWrapText(true);
        VBox heading = new VBox(6, brand, description);
        heading.setAlignment(Pos.CENTER);
        heading.setMaxWidth(Double.MAX_VALUE);

        Button backButton = new Button("‹");
        backButton.getStyleClass().add("back-button");
        backButton.setAccessibleText("Giriş ekranına dön");
        backButton.setOnAction(event -> onBack.run());
        HBox navigationRow = new HBox(backButton);
        navigationRow.setAlignment(Pos.CENTER_LEFT);

        tableGrid.setAlignment(Pos.CENTER);
        tableGrid.setHgap(12);
        tableGrid.setVgap(12);
        tableGrid.setPrefWrapLength(650);
        tableGrid.setMaxWidth(Double.MAX_VALUE);
        tableGrid.setPadding(new Insets(10));

        ScrollPane tableScroll = new ScrollPane(tableGrid);
        tableScroll.setFitToWidth(true);
        tableScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        tableScroll.getStyleClass().add("ready-orders-scroll");
        VBox.setVgrow(tableScroll, Priority.ALWAYS);

        Label availableLegend = new Label("Boş");
        availableLegend.getStyleClass().addAll("legend-item", "legend-available");
        Label occupiedLegend = new Label("Dolu");
        occupiedLegend.getStyleClass().addAll("legend-item", "legend-occupied");
        HBox legend = new HBox(12, availableLegend, occupiedLegend);
        legend.setAlignment(Pos.CENTER);

        VBox tableArea = new VBox(12, tableScroll, legend);
        HBox.setHgrow(tableArea, Priority.ALWAYS);
        VBox.setVgrow(tableArea, Priority.ALWAYS);

        selectedTableName.getStyleClass().add("table-card-number");
        selectedTableStatus.getStyleClass().add("table-card-status");
        changeStatusButton.getStyleClass().addAll("secondary-button", "small-status-button");
        changeStatusButton.setMaxWidth(Double.MAX_VALUE);
        changeStatusButton.setOnAction(event -> handleTableAction());

        orderButton.getStyleClass().add("primary-button");
        orderButton.setMaxWidth(Double.MAX_VALUE);
        orderButton.setOnAction(event -> {
            if (selectedTableNumber > 0) {
                onOrderRequested.accept(selectedTableNumber);
            }
        });

        Label tableOrdersTitle = new Label("Masa siparişleri");
        tableOrdersTitle.getStyleClass().add("ready-orders-title");
        tableOrdersList.setFillWidth(true);
        tableOrdersScroll.setFitToWidth(true);
        tableOrdersScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        tableOrdersScroll.setPrefViewportHeight(150);
        tableOrdersScroll.setMinHeight(60);
        tableOrdersScroll.setMaxHeight(180);
        tableOrdersScroll.getStyleClass().add("ready-orders-scroll");
        tableOrdersSection.getChildren().addAll(tableOrdersTitle, tableOrdersScroll);
        tableOrdersSection.getStyleClass().add("ready-orders-section");
        tableOrdersSection.setVisible(false);
        tableOrdersSection.setManaged(false);

        actionMessage.getStyleClass().add("table-selection-message");
        actionMessage.setWrapText(true);
        actionMessage.setMaxWidth(Double.MAX_VALUE);
        selectedTablePanel.getStyleClass().add("selected-table-panel");
        selectedTablePanel.setAlignment(Pos.TOP_LEFT);
        selectedTablePanel.setPrefWidth(240);
        selectedTablePanel.setMinWidth(210);
        selectedTablePanel.setVisible(false);
        selectedTablePanel.setManaged(false);
        selectedTablePanel.getChildren().addAll(
                selectedTableName,
                selectedTableStatus,
                tableOrdersSection,
                orderButton,
                changeStatusButton,
                actionMessage
        );

        HBox mainContent = new HBox(18, tableArea, selectedTablePanel);
        HBox.setHgrow(tableArea, Priority.ALWAYS);
        VBox.setVgrow(mainContent, Priority.ALWAYS);

        getChildren().addAll(navigationRow, heading, mainContent);
        refreshTableCards();
    }

    private void refreshTableCards() {
        tableGrid.getChildren().clear();

        for (int index = 0; index < tableService.getTableCount(); index++) {
            CafeTable table = tableService.getTableAt(index);
            if (table != null) {
                tableGrid.getChildren().add(createTableCard(table));
            }
        }

        if (tableService.getTableCount() == 0) {
            tableGrid.getChildren().add(EmptyState.create(
                    "Henüz masa yok", "Masalar eklendiğinde burada listelenecek."));
        }

        if (selectedTableNumber > 0) {
            updateSelectedTablePanel();
        }
    }

    private VBox createTableCard(CafeTable table) {
        int tableNumber = table.getTableNumber();
        boolean occupied = table.isOccupied();

        Label tableIcon = new Label();
        tableIcon.setGraphic(createTableIcon());
        Label number = new Label("Masa " + tableNumber);
        number.getStyleClass().add("table-card-number");
        HBox nameRow = new HBox(7, tableIcon, number);
        nameRow.setAlignment(Pos.CENTER_LEFT);
        Label status = new Label(occupied ? "Dolu" : "Boş");
        status.getStyleClass().add("table-card-status");

        VBox card = new VBox(7, nameRow, status);
        if (occupied) {
            int pendingQuantity = 0;
            for (OrderStore.TableSnapshot order : orderStore.getOpenTableOrders()) {
                if (order.tableNumber() != tableNumber) continue;
                for (OrderStore.ItemSnapshot item : order.items()) {
                    if (item.status() != OrderStore.Status.DELIVERED
                            && item.status() != OrderStore.Status.CANCELLED) pendingQuantity += item.quantity();
                }
            }

            Label pending = new Label(pendingQuantity == 0
                    ? "Bekleyen sipariş yok"
                    : pendingQuantity + " ürün bekliyor");
            pending.getStyleClass().addAll("table-card-pending", pendingQuantity > 0
                    ? "table-card-pending-active"
                    : "table-card-pending-empty");
            card.getChildren().add(pending);
        }
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefSize(170, 132);
        card.getStyleClass().addAll("table-card", occupied ? "table-occupied" : "table-available");
        HoverAnimator.install(card, 1.02);
        card.setFocusTraversable(true);
        card.setAccessibleText("Masa " + tableNumber + (occupied ? ", dolu" : ", boş"));
        if (tableNumber == animatedTableNumber) animateTableStatus(card);
        if (tableNumber == selectedTableNumber) {
            card.getStyleClass().add("table-card-selected");
        }
        card.setOnMouseClicked(event -> selectTable(tableNumber));
        card.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) {
                selectTable(tableNumber);
                event.consume();
            }
        });
        return card;
    }

    private Group createTableIcon() {
        Color outline = Color.web("#68432F");
        Rectangle tabletop = new Rectangle(2, 3, 22, 6);
        tabletop.setArcWidth(3);
        tabletop.setArcHeight(3);
        tabletop.setFill(Color.web("#C6A486"));
        tabletop.setStroke(outline);
        tabletop.setStrokeWidth(1.4);

        Line leftFrontLeg = new Line(6, 9, 5, 21);
        Line rightFrontLeg = new Line(20, 9, 21, 21);
        Line leftBackLeg = new Line(9, 9, 9, 19);
        Line rightBackLeg = new Line(17, 9, 17, 19);
        for (Line leg : new Line[]{leftFrontLeg, rightFrontLeg, leftBackLeg, rightBackLeg}) {
            leg.setStroke(outline);
            leg.setStrokeWidth(2);
            leg.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        }
        return new Group(tabletop, leftFrontLeg, rightFrontLeg, leftBackLeg, rightBackLeg);
    }

    private void selectTable(int tableNumber) {
        selectedTableNumber = tableNumber;
        actionMessage.setText("");
        selectedTablePanel.setVisible(true);
        selectedTablePanel.setManaged(true);
        refreshTableCards();
    }

    private void animateTableStatus(javafx.scene.Node card) {
        FadeTransition fade = new FadeTransition(javafx.util.Duration.millis(220), card);
        fade.setFromValue(0.75);
        fade.setToValue(1.0);
        fade.play();
        ScaleTransition scale = new ScaleTransition(javafx.util.Duration.millis(220), card);
        scale.setFromX(0.97);
        scale.setFromY(0.97);
        scale.setToX(1.0);
        scale.setToY(1.0);
        scale.play();
    }

    private void updateSelectedTablePanel() {
        CafeTable selectedTable = tableService.findByTableNumber(selectedTableNumber);
        if (selectedTable == null) {
            selectedTablePanel.setVisible(false);
            selectedTablePanel.setManaged(false);
            selectedTableNumber = -1;
            return;
        }

        selectedTableName.setText("Masa " + selectedTable.getTableNumber());
        selectedTableStatus.setText(selectedTable.isOccupied() ? "Durum: Dolu" : "Durum: Boş");
        changeStatusButton.setText("Masayı Dolu Yap");
        changeStatusButton.getStyleClass().remove("payment-button");
        changeStatusButton.setVisible(!selectedTable.isOccupied());
        changeStatusButton.setManaged(!selectedTable.isOccupied());
        orderButton.setDisable(!selectedTable.isOccupied());
        if (!selectedTable.isOccupied() && actionMessage.getText().isEmpty()) {
            actionMessage.setText("Sipariş için önce masayı dolu yapın.");
        }
        selectedTablePanel.getStyleClass().removeAll("table-available", "table-occupied");
        selectedTablePanel.getStyleClass().add(selectedTable.isOccupied() ? "table-occupied" : "table-available");
        updateTableOrders();
    }

    private void updateTableOrders() {
        tableOrdersList.getChildren().clear();
        CafeTable selectedTable = tableService.findByTableNumber(selectedTableNumber);
        if (selectedTable == null || !selectedTable.isOccupied()) {
            tableOrdersSection.setVisible(false);
            tableOrdersSection.setManaged(false);
            return;
        }

        int displayedItemCount = 0;
        for (OrderStore.TableSnapshot tableOrder : orderStore.getTableOrders()) {
            if (tableOrder.tableNumber() == selectedTableNumber) {
                for (OrderStore.ItemSnapshot item : tableOrder.items()) {
                    tableOrdersList.getChildren().add(createTableOrderRow(item));
                    displayedItemCount++;
                }
            }
        }

        if (displayedItemCount == 0) {
            tableOrdersList.getChildren().add(EmptyState.create(
                    "Henüz sipariş yok", "Bu masaya gönderilen siparişler burada görünür."));
        }
        tableOrdersSection.setVisible(true);
        tableOrdersSection.setManaged(true);
    }

    private VBox createTableOrderRow(OrderStore.ItemSnapshot item) {
        Label product = new Label(item.quantity() + " × " + item.productName());
        product.getStyleClass().add("ready-order-product");
        product.setWrapText(true);
        HBox.setHgrow(product, Priority.ALWAYS);

        Label status = new Label(item.status().label());
        status.getStyleClass().addAll("ticket-status", statusStyle(item.status()));
        HBox itemHeading = new HBox(7, product, status);
        itemHeading.setAlignment(Pos.CENTER_LEFT);

        VBox orderRow = new VBox(5, itemHeading);
        orderRow.getStyleClass().add("ready-order-row");
        if (item.status() == OrderStore.Status.READY) {
            Button deliveredButton = new Button("Teslim edildi");
            deliveredButton.getStyleClass().add("delivery-confirm-button");
            deliveredButton.setOnAction(event -> {
                if (orderStore.markItemDelivered(selectedTableNumber, item.id())) {
                    actionMessage.setText("Servis edildi: " + item.productName());
                    updateSelectedTablePanel();
                }
            });
            HBox deliveryAction = new HBox(deliveredButton);
            deliveryAction.setAlignment(Pos.CENTER_RIGHT);
            orderRow.getChildren().add(deliveryAction);
        }
        return orderRow;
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

    private void handleTableAction() {
        CafeTable selectedTable = tableService.findByTableNumber(selectedTableNumber);
        if (selectedTable == null) {
            actionMessage.setText("Seçilen masa bulunamadı.");
            return;
        }

        if (selectedTable.isOccupied()) return;

        try {
            boolean saved = tableService.setTableOccupiedAndSave(
                    selectedTableNumber,
                    true,
                    tableFilePath
            );
            if (saved) {
                actionMessage.setText("Masa dolu olarak kaydedildi.");
                animatedTableNumber = selectedTableNumber;
                refreshTableCards();
                animatedTableNumber = -1;
            } else {
                actionMessage.setText("Masa durumu kaydedilemedi.");
            }
        } catch (IOException exception) {
            actionMessage.setText("Masa durumu kaydedilemedi.");
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Masa durumu kaydedilemedi");
            alert.setHeaderText("Değişiklik dosyaya yazılamadı.");
            alert.setContentText(exception.getMessage());
            alert.showAndWait();
            updateSelectedTablePanel();
            refreshTableCards();
        }
    }

}
