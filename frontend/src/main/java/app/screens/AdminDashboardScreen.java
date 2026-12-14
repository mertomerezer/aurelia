package app.screens;

import app.ui.HoverAnimator;
import app.ui.EscapeBackHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class AdminDashboardScreen extends BorderPane {

    public AdminDashboardScreen(Runnable onBack, Consumer<String> onModuleSelected) {
        EscapeBackHandler.install(this, onBack);
        getStyleClass().add("admin-page");
        setPadding(new Insets(24, 32, 24, 32));

        Button backButton = new Button("‹");
        backButton.getStyleClass().add("back-button");
        backButton.setAccessibleText("Giriş ekranına dön");
        backButton.setOnAction(event -> onBack.run());

        Label brand = new Label("AURELIA ROASTERY");
        brand.getStyleClass().add("admin-brand");
        Label title = new Label("Yönetim");
        title.getStyleClass().add("admin-title");
        Label description = new Label("Kafe yönetim araçlarına buradan ulaşabilirsin.");
        description.getStyleClass().add("admin-description");
        description.setWrapText(true);
        VBox heading = new VBox(10, brand, title, description);
        heading.setAlignment(Pos.CENTER);
        StackPane header = new StackPane(heading);
        HBox navigation = new HBox(backButton);
        navigation.setAlignment(Pos.CENTER_LEFT);
        header.getChildren().add(navigation);
        StackPane.setAlignment(navigation, Pos.TOP_LEFT);
        header.setMaxWidth(Double.MAX_VALUE);
        header.setPadding(new Insets(0, 0, 24, 0));
        setTop(header);
        BorderPane.setAlignment(header, Pos.TOP_CENTER);

        GridPane modules = new GridPane();
        modules.setHgap(18);
        modules.setVgap(18);
        modules.setMaxWidth(Double.MAX_VALUE);
        ColumnConstraints firstColumn = new ColumnConstraints();
        firstColumn.setPercentWidth(50);
        ColumnConstraints secondColumn = new ColumnConstraints();
        secondColumn.setPercentWidth(50);
        modules.getColumnConstraints().addAll(firstColumn, secondColumn);
        modules.add(createModule("Menü ve ürünler", "Ürün ekle, bilgilerini ve fiyatlarını güncelle veya sil.",
                () -> onModuleSelected.accept("products")), 0, 0);
        modules.add(createModule("Masa yönetimi", "Masa ekle, sil ve masa bilgilerini yönet.",
                () -> onModuleSelected.accept("tables")), 1, 0);
        modules.add(createModule("Gün Sonu Raporu", "Günlük satış ve ürün özetlerini görüntüle.",
                () -> onModuleSelected.accept("daily-report")), 0, 1);
        modules.add(createModule("Kullanıcı ve roller", "Kullanıcı ekle, rollerini düzenle veya kullanıcıları sil.",
                () -> onModuleSelected.accept("users")), 1, 1);
        VBox.setVgrow(modules, Priority.ALWAYS);

        VBox content = new VBox(10, modules);
        content.setFillWidth(true);
        content.setMaxWidth(1280);
        VBox.setMargin(modules, new Insets(16, 0, 0, 0));
        setCenter(content);
    }

    private VBox createModule(String title, String description, Runnable onOpen) {
        Label moduleTitle = new Label(title);
        moduleTitle.getStyleClass().add("admin-module-title");
        Label moduleDescription = new Label(description);
        moduleDescription.getStyleClass().add("admin-module-description");
        moduleDescription.setWrapText(true);
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        Label availability = new Label(onOpen == null ? "Hazırlanıyor" : "Aç");
        availability.getStyleClass().add(onOpen == null ? "admin-module-status" : "admin-module-action");

        VBox card = new VBox(10, moduleTitle, moduleDescription, spacer, availability);
        card.setPadding(new Insets(20));
        card.setPrefSize(420, 190);
        card.setMaxWidth(Double.MAX_VALUE);
        card.getStyleClass().add("admin-module-card");
        HoverAnimator.install(card, 1.015);
        if (onOpen != null) {
            card.getStyleClass().add("admin-module-card-active");
            card.setOnMouseClicked(event -> onOpen.run());
        }
        return card;
    }
}
