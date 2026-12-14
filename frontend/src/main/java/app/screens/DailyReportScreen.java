package app.screens;

import app.ui.EscapeBackHandler;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.DailyReport;
import service.DailyReportService;

public class DailyReportScreen extends BorderPane {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("tr-TR"));

    private final DailyReportService reportService;
    private final String paymentFilePath;
    private final Path reportsDirectory;
    private final DatePicker reportDate = new DatePicker(LocalDate.now());
    private final Label selectedDateLabel = new Label();
    private final Label paymentCountValue = new Label("—");
    private final Label orderCountValue = new Label("—");
    private final Label totalCollectedValue = new Label("—");
    private final TextArea paymentDetails = new TextArea();
    private DailyReport currentReport;

    public DailyReportScreen(
            DailyReportService reportService,
            String paymentFilePath,
            Path reportsDirectory,
            Runnable onBack) {
        this.reportService = Objects.requireNonNull(reportService, "reportService");
        this.paymentFilePath = Objects.requireNonNull(paymentFilePath, "paymentFilePath");
        this.reportsDirectory = Objects.requireNonNull(reportsDirectory, "reportsDirectory");
        Objects.requireNonNull(onBack, "onBack");

        EscapeBackHandler.install(this, onBack);
        getStyleClass().add("admin-page");
        getStyleClass().add("daily-report-page");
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

        Label title = new Label("Gün Sonu Raporu");
        title.getStyleClass().add("admin-title");
        Label description = new Label("Ödeme alınan günün sipariş ve tahsilat özetini incele.");
        description.getStyleClass().add("admin-description");

        reportDate.getStyleClass().add("input-field");
        reportDate.setPromptText("Rapor tarihi");
        Button showReportButton = new Button("Raporu göster");
        showReportButton.getStyleClass().add("admin-add-button");
        showReportButton.setOnAction(event -> showReport());
        Button exportButton = new Button("PDF olarak kaydet");
        exportButton.getStyleClass().add("admin-add-button");
        exportButton.setOnAction(event -> exportReport());

        HBox dateControls = new HBox(10, reportDate, showReportButton, exportButton);
        dateControls.setAlignment(Pos.CENTER_LEFT);
        selectedDateLabel.getStyleClass().add("admin-report-date");

        HBox summaryCards = new HBox(14,
                createMetricCard("Ödenen sipariş", orderCountValue,
                        "Seçilen gündeki fişler", "report-orders"),
                createMetricCard("Ödeme adedi", paymentCountValue,
                        "Alınan masa ödemeleri", "report-payments"),
                createMetricCard("Toplam tahsilat", totalCollectedValue,
                        "Seçilen gündeki tahsilat", "report-sales"));

        Label detailsTitle = new Label("Ödeme dökümü");
        detailsTitle.getStyleClass().add("admin-report-section-title");
        paymentDetails.setEditable(false);
        paymentDetails.setWrapText(true);
        paymentDetails.setPrefRowCount(10);
        paymentDetails.getStyleClass().add("admin-report-details");
        VBox detailsSection = new VBox(10, detailsTitle, paymentDetails);
        detailsSection.getStyleClass().add("admin-report-products");

        VBox reportContent = new VBox(14,
                dateControls, selectedDateLabel, summaryCards, detailsSection);
        reportContent.setFillWidth(true);
        reportContent.setMaxWidth(1280);
        ScrollPane scroll = new ScrollPane(reportContent);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("barista-ticket-scroll");

        VBox content = new VBox(10, title, description, scroll);
        content.setFillWidth(true);
        content.setMaxWidth(1280);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        setCenter(content);

        showReport();
    }

    private VBox createMetricCard(String title, Label value, String detail, String style) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("report-metric-title");
        value.getStyleClass().add("report-metric-value");
        Label detailLabel = new Label(detail);
        detailLabel.getStyleClass().add("report-metric-detail");
        VBox card = new VBox(7, titleLabel, value, detailLabel);
        card.getStyleClass().addAll("report-metric-card", style);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    private void showReport() {
        LocalDate date = reportDate.getValue();
        if (date == null) {
            selectedDateLabel.setText("Geçerli bir rapor tarihi seç.");
            return;
        }

        DailyReport report = reportService.generateReport(date, paymentFilePath);
        if (report == null) {
            currentReport = null;
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Rapor oluşturulamadı");
            alert.setHeaderText("Ödeme kayıtları okunamadı.");
            alert.setContentText("payments.txt dosyasını kontrol edip tekrar dene.");
            alert.showAndWait();
            return;
        }

        currentReport = report;
        selectedDateLabel.setText("Seçilen tarih: " + date.format(DATE_FORMAT));
        paymentCountValue.setText(Integer.toString(report.getPaymentCount()));
        orderCountValue.setText(Integer.toString(report.getPaidOrderCount()));
        totalCollectedValue.setText(formatPrice(report.getTotalCollected()));
        paymentDetails.setText(report.getPaymentDetails().length() == 0
                ? "Bu tarihte ödeme kaydı bulunamadı."
                : report.getPaymentDetails());
    }

    private void exportReport() {
        if (currentReport == null) {
            return;
        }

        Path outputFile = reportsDirectory.resolve(
                "gun-sonu-" + currentReport.getReportDate() + ".pdf");
        if (reportService.exportToPdf(currentReport, outputFile.toString())) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Rapor kaydedildi");
            alert.setHeaderText("PDF raporu oluşturuldu.");
            alert.setContentText(outputFile.toAbsolutePath().toString());
            alert.showAndWait();
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Rapor kaydedilemedi");
            alert.setHeaderText("PDF dosyası oluşturulamadı.");
            String errorMessage = reportService.getLastPdfErrorMessage();
            alert.setContentText(errorMessage == null
                    ? "Bilinmeyen PDF oluşturma hatası."
                    : errorMessage);
            alert.showAndWait();
        }
    }

    private String formatPrice(double amount) {
        return String.format(Locale.forLanguageTag("tr-TR"), "%,.2f ₺", amount);
    }
}
