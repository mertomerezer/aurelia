package app.screens;

import app.ui.EmptyState;
import app.ui.EscapeBackHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.CafeTable;
import service.TableService;

import java.io.IOException;
import java.util.Objects;

public class TableManagementScreen extends BorderPane {

    private final TableService tableService;
    private final String tableFilePath;
    private final VBox tableList = new VBox(10);

    public TableManagementScreen(TableService tableService, String tableFilePath, Runnable onBack) {
        this.tableService = Objects.requireNonNull(tableService, "tableService");
        this.tableFilePath = Objects.requireNonNull(tableFilePath, "tableFilePath");
        Objects.requireNonNull(onBack, "onBack");
        EscapeBackHandler.install(this, onBack);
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

        Label title = new Label("Masa yönetimi");
        title.getStyleClass().add("admin-title");
        Label description = new Label("Masaları ekle, numaralarını ve durumlarını düzenle.");
        description.getStyleClass().add("admin-description");

        Button addButton = new Button("+ Masa ekle");
        addButton.getStyleClass().add("admin-add-button");
        addButton.setOnAction(event -> showTableDialog(null));
        HBox toolbar = new HBox(addButton);
        toolbar.setAlignment(Pos.CENTER_RIGHT);

        tableList.setFillWidth(true);
        ScrollPane scroll = new ScrollPane(tableList);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("barista-ticket-scroll");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox content = new VBox(14, title, description, toolbar, scroll);
        content.setFillWidth(true);
        content.setMaxWidth(1280);
        setCenter(content);
        renderTables();
    }

    private void renderTables() {
        tableList.getChildren().clear();
        CafeTable[] tables = new CafeTable[tableService.getTableCount()];
        int count = 0;
        for (int index = 0; index < tableService.getTableCount(); index++) {
            CafeTable table = tableService.getTableAt(index);
            if (table != null) tables[count++] = table;
        }
        for (int index = 1; index < count; index++) {
            CafeTable value = tables[index];
            int previous = index - 1;
            while (previous >= 0 && tables[previous].getTableNumber() > value.getTableNumber()) {
                tables[previous + 1] = tables[previous];
                previous--;
            }
            tables[previous + 1] = value;
        }
        for (int index = 0; index < count; index++) tableList.getChildren().add(createTableRow(tables[index]));
        if (tableService.getTableCount() == 0) {
            VBox empty = EmptyState.create("Henüz masa yok", "Masa ekleyince garson ekranında görünür.");
            empty.getStyleClass().add("admin-empty-state");
            tableList.getChildren().add(empty);
        }
    }

    private HBox createTableRow(CafeTable table) {
        Label name = new Label("Masa " + table.getTableNumber());
        name.getStyleClass().add("admin-product-name");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button editButton = new Button("Düzenle");
        editButton.getStyleClass().add("admin-row-button");
        editButton.setOnAction(event -> showTableDialog(table));
        Button deleteButton = new Button("Sil");
        deleteButton.getStyleClass().add("admin-delete-button");
        deleteButton.setOnAction(event -> confirmDelete(table));

        HBox row = new HBox(12, name, spacer, editButton, deleteButton);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("admin-product-row");
        return row;
    }

    private void showTableDialog(CafeTable existing) {
        boolean editing = existing != null;
        Dialog<Integer> dialog = new Dialog<>();
        dialog.setTitle(editing ? "Masa numarasını düzenle" : "Masa ekle");
        dialog.setHeaderText(editing ? "Yeni masa numarasını gir." : "Eklenecek masa numarasını gir.");
        ButtonType cancelButton = new ButtonType("Vazgeç", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, cancelButton);

        TextField numberField = new TextField(editing ? Integer.toString(existing.getTableNumber()) : suggestTableNumber());
        numberField.setPromptText("Masa numarası");
        numberField.getStyleClass().add("input-field");
        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.add(new Label("Masa numarası"), 0, 0);
        form.add(numberField, 1, 0);
        dialog.getDialogPane().setContent(form);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        saveButton.setText(editing ? "Kaydet" : "Ekle");
        saveButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            try {
                int number = Integer.parseInt(numberField.getText().trim());
                if (number <= 0 || isDuplicateNumber(number, existing)) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException exception) {
                Alert warning = new Alert(Alert.AlertType.WARNING);
                warning.setTitle("Masa numarasını kontrol et");
                warning.setHeaderText("Bu masa numarası kullanılamaz.");
                warning.setContentText("Pozitif ve kullanılmayan bir numara gir.");
                warning.showAndWait();
                event.consume();
            }
        });
        dialog.setResultConverter(button -> button == ButtonType.OK
                ? Integer.parseInt(numberField.getText().trim())
                : null);
        dialog.showAndWait().ifPresent(number -> {
            if (editing) {
                actionMessage("Masa numarası düzenleme henüz desteklenmiyor.");
            } else {
                try {
                    if (!tableService.addTableAndSave(new CafeTable(number, false), tableFilePath)) {
                        showError("Bu masa numarası zaten mevcut.");
                    }
                } catch (IOException exception) {
                    showError("Masa dosyaya kaydedilemedi: " + exception.getMessage());
                }
            }
            renderTables();
        });
    }

    private boolean isDuplicateNumber(int number, CafeTable editing) {
        CafeTable existing = tableService.findByTableNumber(number);
        return existing != null && existing != editing;
    }

    private String suggestTableNumber() {
        int candidate = 1;
        while (isDuplicateNumber(candidate, null)) candidate++;
        return Integer.toString(candidate);
    }

    private void confirmDelete(CafeTable table) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Masayı sil");
        confirmation.setHeaderText("Masa " + table.getTableNumber() + " silinsin mi?");
        confirmation.setContentText("Masa dosyadan da kaldırılacak.");
        ButtonType deleteButton = new ButtonType("Sil");
        confirmation.getButtonTypes().setAll(deleteButton,
                new ButtonType("Vazgeç", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE));
        if (confirmation.showAndWait().filter(deleteButton::equals).isPresent()) {
            if (!tableService.removeTable(table.getTableNumber())) {
                showError("Dolu masa silinemez.");
            } else {
                try {
                    tableService.saveToFile(tableFilePath);
                } catch (IOException exception) {
                    showError("Masa dosyaya kaydedilemedi: " + exception.getMessage());
                }
            }
            renderTables();
        }
    }

    private void actionMessage(String message) {
        Alert information = new Alert(Alert.AlertType.INFORMATION, message);
        information.showAndWait();
    }

    private void showError(String message) {
        Alert error = new Alert(Alert.AlertType.ERROR, message);
        error.showAndWait();
    }
}
