package screens;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Admin için örnek günlük satış raporu arayüzü. */
public class DailyReportScreen extends BorderPane {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("tr-TR"));
    private static final List<ProductSale> SAMPLE_SALES = List.of(
            new ProductSale("Latte", 58, 5_220),
            new ProductSale("Americano", 42, 3_150),
            new ProductSale("Cappuccino", 31, 2_635),
            new ProductSale("Cheesecake", 18, 2_160),
            new ProductSale("Iced Latte", 20, 1_900),
            new ProductSale("Espresso", 35, 2_275),
            new ProductSale("Brownie", 11, 1_100),
            new ProductSale("Çay", 20, 700)
    );

    private final DatePicker reportDate = new DatePicker(LocalDate.now());
    private final Label selectedDateLabel = new Label();

    public DailyReportScreen(Runnable onBack) {
        Objects.requireNonNull(onBack, "onBack");
        getStyleClass().add("admin-page");
        setPadding(new Insets(24, 32, 28, 32));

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
        StackPane.setAlignment(navigation, Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 0, 24, 0));
        header.setMaxWidth(Double.MAX_VALUE);
        setTop(header);
        BorderPane.setAlignment(header, Pos.TOP_CENTER);

        Label title = new Label("Gün Sonu Raporu");
        title.getStyleClass().add("admin-title");
        Label description = new Label("Günlük sipariş ve net satış özetini incele.");
        description.getStyleClass().add("admin-description");

        reportDate.getStyleClass().add("input-field");
        reportDate.setPromptText("Rapor tarihi");
        Button showReportButton = new Button("Raporu göster");
        showReportButton.getStyleClass().add("admin-add-button");
        showReportButton.setOnAction(event -> updateSelectedDate());
        HBox dateControls = new HBox(10, reportDate, showReportButton);
        dateControls.setAlignment(Pos.CENTER_LEFT);
        selectedDateLabel.getStyleClass().add("admin-report-date");
        updateSelectedDate();

        HBox summaryCards = new HBox(14,
                createMetricCard("Sipariş adedi", "48", "Gün içindeki siparişler", "report-orders"),
                createMetricCard("Net satış", "19.140,00 ₺", "İptal edilenler hariç", "report-sales"),
                createMetricCard("İptal adedi", "3", "İptal edilen sipariş", "report-cancelled")
        );

        Label productTitle = new Label("Ürün satışları");
        productTitle.getStyleClass().add("admin-report-section-title");
        Label productHint = new Label("Tutarlar iptal edilen ürünleri içermez.");
        productHint.getStyleClass().add("admin-description");
        VBox productRows = new VBox(8);
        for (ProductSale sale : SAMPLE_SALES) {
            productRows.getChildren().add(createProductSaleRow(sale));
        }
        VBox productSection = new VBox(10, productTitle, productHint, productRows);
        productSection.getStyleClass().add("admin-report-products");

        VBox reportContent = new VBox(14, dateControls, selectedDateLabel, summaryCards, productSection);
        reportContent.setFillWidth(true);
        ScrollPane scroll = new ScrollPane(reportContent);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("barista-ticket-scroll");

        VBox content = new VBox(10, title, description, scroll);
        content.setFillWidth(true);
        content.setMaxWidth(1280);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        setCenter(content);
    }

    private VBox createMetricCard(String title, String value, String detail, String style) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("report-metric-title");
        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("report-metric-value");
        Label detailLabel = new Label(detail);
        detailLabel.getStyleClass().add("report-metric-detail");
        VBox card = new VBox(7, titleLabel, valueLabel, detailLabel);
        card.getStyleClass().addAll("report-metric-card", style);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    private HBox createProductSaleRow(ProductSale sale) {
        Label name = new Label(sale.productName);
        name.getStyleClass().add("admin-product-name");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label quantity = new Label(sale.quantity + " adet");
        quantity.getStyleClass().add("admin-product-category");
        Label total = new Label(formatPrice(sale.total));
        total.getStyleClass().add("admin-product-price");
        HBox row = new HBox(14, name, spacer, quantity, total);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("admin-report-product-row");
        return row;
    }

    private void updateSelectedDate() {
        LocalDate date = reportDate.getValue();
        if (date == null) {
            selectedDateLabel.setText("Geçerli bir rapor tarihi seç.");
            return;
        }
        selectedDateLabel.setText("Seçilen tarih: " + date.format(DATE_FORMAT) + " · Örnek rapor verisi");
    }

    private String formatPrice(double amount) {
        return String.format(Locale.forLanguageTag("tr-TR"), "%,.2f ₺", amount);
    }

    private record ProductSale(String productName, int quantity, double total) {
    }
}
