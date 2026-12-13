package persistence;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import model.DailyReport;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

public class DailyReportPdfFileManager {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private String lastErrorMessage;

    public String getLastErrorMessage() {
        return lastErrorMessage;
    }

    public boolean saveReport(DailyReport report, String filePath) {
        lastErrorMessage = null;
        if (report == null || filePath == null || filePath.length() == 0) {
            lastErrorMessage = "Rapor veya hedef dosya yolu boş.";
            return false;
        }

        File outputFile = new File(filePath);
        File parentDirectory = outputFile.getParentFile();
        if (parentDirectory != null
                && !parentDirectory.exists()
                && !parentDirectory.mkdirs()) {
            lastErrorMessage = "Rapor klasörü oluşturulamadı: " + parentDirectory.getAbsolutePath();
            return false;
        }

        try (PDDocument document = new PDDocument();
             InputStream embeddedFont = openFontStream()) {
            if (embeddedFont == null) {
                lastErrorMessage = "PDF için Noto Sans fontu bulunamadı.";
                return false;
            }

            PDFont font = PDType0Font.load(document, embeddedFont);
            try (PageCursor page = new PageCursor(document, font)) {
                page.writeLine("AURELIA ROASTERY", 19, 28);
                page.writeLine("Gün Sonu Raporu", 16, 25);
                page.writeLine("Tarih: " + report.getReportDate().format(DATE_FORMAT), 11, 23);
                page.writeLine("Toplam tahsilat: "
                        + String.format(Locale.forLanguageTag("tr-TR"), "%,.2f TL", report.getTotalCollected()), 12, 20);
                page.writeLine("Ödeme sayısı: " + report.getPaymentCount(), 11, 19);
                page.writeLine("Ödenen sipariş sayısı: " + report.getPaidOrderCount(), 11, 25);
                page.writeLine("Ödeme dökümü", 13, 21);

                if (report.getPaymentDetails().length() == 0) {
                    page.writeLine("Bu tarihte ödeme kaydı bulunamadı.", 10, 17);
                } else {
                    try (BufferedReader reader = new BufferedReader(
                            new StringReader(report.getPaymentDetails()))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            page.writeLine(line, 9, 16);
                        }
                    }
                }
            }

            document.save(outputFile);
            return true;
        } catch (IOException | RuntimeException exception) {
            lastErrorMessage = exception.getClass().getSimpleName()
                    + (exception.getMessage() == null ? "" : ": " + exception.getMessage());
            return false;
        }
    }

    private InputStream openFontStream() throws IOException {
        InputStream resourceStream = getClass().getResourceAsStream("/fonts/NotoSans-Regular.ttf");
        if (resourceStream != null) {
            return resourceStream;
        }

        Path fontPath = Path.of("src", "main", "resources", "fonts", "NotoSans-Regular.ttf");
        if (!Files.isRegularFile(fontPath)) {
            fontPath = Path.of("frontend", "src", "main", "resources", "fonts", "NotoSans-Regular.ttf");
        }
        if (Files.isRegularFile(fontPath)) {
            return new FileInputStream(fontPath.toFile());
        }
        return null;
    }

    private static final class PageCursor implements AutoCloseable {
        private final PDDocument document;
        private final PDFont font;
        private PDPage page;
        private PDPageContentStream content;
        private float y;

        private PageCursor(PDDocument document, PDFont font) throws IOException {
            this.document = document;
            this.font = font;
            newPage();
        }

        private void writeLine(String text, float fontSize, float lineHeight) throws IOException {
            if (y < 55) {
                newPage();
            }

            content.beginText();
            content.setFont(font, fontSize);
            content.newLineAtOffset(48, y);
            content.showText(text);
            content.endText();
            y -= lineHeight;
        }

        private void newPage() throws IOException {
            if (content != null) {
                content.close();
            }
            page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            content = new PDPageContentStream(document, page);
            content.setNonStrokingColor(0.32f, 0.22f, 0.15f);
            y = page.getMediaBox().getHeight() - 54;
        }

        @Override
        public void close() throws IOException {
            if (content != null) {
                content.close();
                content = null;
            }
        }
    }
}
