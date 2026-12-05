package screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.CafeTable;
import service.TableService;
import java.util.Objects;


public class WaiterTablesScreen extends VBox {

    public WaiterTablesScreen(TableService tableService, Runnable onBack) {
        Objects.requireNonNull(tableService, "tableService");
        Objects.requireNonNull(onBack, "onBack");
        getStyleClass().add("tables-page");
        setSpacing(16);
        setPadding(new Insets(22, 32, 22, 32));

        Label brand = new Label("AURELIA ROASTERY");
        brand.getStyleClass().add("tables-brand");

        Label description = new Label("Masa seçerek sipariş giriniz.");
        description.getStyleClass().add("tables-description");

        VBox heading = new VBox(6, brand, description);
        heading.setAlignment(Pos.CENTER);
        heading.setMaxWidth(Double.MAX_VALUE);

        Button backButton = new Button("←");
        backButton.getStyleClass().add("back-button");
        backButton.setAccessibleText("Giriş ekranına dön");
        backButton.setOnAction(event -> onBack.run());
        HBox navigationRow = new HBox(backButton);
        navigationRow.setAlignment(Pos.CENTER_LEFT);

        Label availableLegend = new Label("Boş");
        availableLegend.getStyleClass().addAll("legend-item", "legend-available");
        Label occupiedLegend = new Label("Dolu");
        occupiedLegend.getStyleClass().addAll("legend-item", "legend-occupied");
        HBox legend = new HBox(12, availableLegend, occupiedLegend);
        legend.setAlignment(Pos.CENTER);

        FlowPane tableGrid = new FlowPane();
        tableGrid.setAlignment(Pos.CENTER);
        tableGrid.setHgap(12);
        tableGrid.setVgap(12);
        tableGrid.setPrefWrapLength(850);
        tableGrid.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(tableGrid, Priority.ALWAYS);

        
        for (int index = 0; index < tableService.getTableCount(); index++) {
            CafeTable table = tableService.getTableAt(index);
            if (table != null) {
                tableGrid.getChildren().add(createTableCard(table, tableService));
            }
        }

        getChildren().addAll(navigationRow, heading, tableGrid, legend);
    }

    private VBox createTableCard(CafeTable table, TableService tableService) {
        int tableNumber = table.getTableNumber();
        boolean occupied = table.isOccupied();
        Label number = new Label("Masa " + tableNumber);
        number.getStyleClass().add("table-card-number");

        Label status = new Label(occupied ? "Dolu" : "Boş");
        status.getStyleClass().add("table-card-status");

        VBox card = new VBox(10, number, status);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefSize(150, 88);
        card.getStyleClass().addAll("table-card", occupied ? "table-occupied" : "table-available");

        card.setOnMouseClicked(event -> {
            getChildren().removeIf(node -> node.getStyleClass().contains("table-selection-message"));
            CafeTable currentTable = tableService.findByTableNumber(tableNumber);
            String action = currentTable != null && currentTable.isOccupied()
                    ? "ek sipariş" : "yeni sipariş";
            Label message = new Label("Masa " + tableNumber + " seçildi. "
                    + action + " ekranını sonraki adımda ekleyeceğiz.");
            message.getStyleClass().add("table-selection-message");
            getChildren().add(message);
        });

        return card;
    }
}
