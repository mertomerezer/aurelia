package app;

import app.orders.OrderStore;
import app.menu.MenuStore;
import javafx.application.Application;
import javafx.animation.FadeTransition;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.CafeTable;
import model.Role;
import service.TableService;
import service.OrderService;
import service.PaymentService;
import service.DailyReportService;
import service.ProductService;
import service.AuthService;
import persistence.UserFileStore;
import structures.CafeTableList;
import structures.UserLinkedList;
import app.screens.LoginScreen;
import app.screens.OrderEntryScreen;
import app.screens.WaiterTablesScreen;
import app.screens.BaristaOrdersScreen;
import app.screens.AdminDashboardScreen;
import app.screens.ProductManagementScreen;
import app.screens.TableManagementScreen;
import app.screens.DailyReportScreen;
import app.screens.UserManagementScreen;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;


public class MainApp extends Application {
    private AuthService authService;
    private DailyReportService dailyReportService;
    private String paymentFilePath;

    @Override
    public void start(Stage stage) {
        loadBundledFonts();
        Path tableFile = resolveTableFile();
        TableService tableService = createTableService(tableFile);
        OrderService orderService = new OrderService();
        String orderFilePath = resolveOrderFile().toString();
        paymentFilePath = resolvePaymentFile().toString();
        PaymentService paymentService = new PaymentService(orderService);
        if (!paymentService.loadPaymentsFromFile(paymentFilePath)) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ödemeler yüklenemedi");
            alert.setHeaderText("Ödeme dosyası okunamadı.");
            alert.setContentText(paymentFilePath);
            alert.showAndWait();
            return;
        }
        OrderStore orderStore = new OrderStore(
                orderService, orderFilePath, paymentService, paymentFilePath);
        dailyReportService = new DailyReportService(orderService);
        MenuStore menuStore = new MenuStore(new ProductService(), resolveProductFile().toString());
        try {
            authService = new AuthService(new UserLinkedList(), new UserFileStore(resolveUserFile()));
            if (!authService.getLoadReport().getErrors().isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Kullanıcı dosyası okunamadı");
                alert.setHeaderText("users.txt içindeki bazı kayıtlar geçersiz.");
                alert.setContentText(authService.getLoadReport().getErrors());
                alert.showAndWait();
            }
        } catch (IOException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Kullanıcılar yüklenemedi");
            alert.setHeaderText("Kullanıcı dosyasına erişilemedi.");
            alert.setContentText(exception.getMessage());
            alert.showAndWait();
            return;
        }
        LoginScreen loginScreen = createLoginScreen(stage, tableService, tableFile, orderStore, menuStore);
        Scene scene = new Scene(loginScreen, 1000, 680);
        scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());
        stage.setTitle("Aurelia Roastery");
        stage.getIcons().add(createCoffeeCupIcon());
        stage.setMinWidth(800);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    private void loadBundledFonts() {
        loadBundledFont("/fonts/CormorantGaramond-Regular.ttf");
        loadBundledFont("/fonts/Lato-Regular.ttf");
        loadBundledFont("/fonts/Lato-Bold.ttf");
    }

    private void loadBundledFont(String resourcePath) {
        try (InputStream fontStream = getClass().getResourceAsStream(resourcePath)) {
            if (fontStream == null || Font.loadFont(fontStream, 12) == null) {
                System.err.println("Font yüklenemedi: " + resourcePath);
            }
        } catch (IOException exception) {
            System.err.println("Font yüklenemedi: " + resourcePath);
            exception.printStackTrace();
        }
    }

    private WritableImage createCoffeeCupIcon() {
        Canvas canvas = new Canvas(128, 128);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        Color coffeeBrown = Color.web("#68432F");
        Color cream = Color.web("#FFF9F0");
        Color background = Color.web("#F2E5D6");

        graphics.setFill(background);
        graphics.fillOval(4, 4, 120, 120);
        graphics.setStroke(coffeeBrown);
        graphics.setLineWidth(4);
        graphics.strokeOval(6, 6, 116, 116);

        graphics.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        graphics.setLineWidth(5);
        graphics.beginPath();
        graphics.moveTo(46, 31);
        graphics.bezierCurveTo(37, 24, 53, 20, 46, 13);
        graphics.moveTo(65, 31);
        graphics.bezierCurveTo(56, 24, 72, 20, 65, 13);
        graphics.moveTo(84, 31);
        graphics.bezierCurveTo(75, 24, 91, 20, 84, 13);
        graphics.stroke();

        graphics.setFill(coffeeBrown);
        graphics.fillOval(82, 49, 34, 36);
        graphics.setFill(background);
        graphics.fillOval(88, 55, 22, 24);

        graphics.beginPath();
        graphics.moveTo(29, 43);
        graphics.lineTo(96, 43);
        graphics.lineTo(87, 91);
        graphics.quadraticCurveTo(63, 101, 39, 91);
        graphics.closePath();
        graphics.setFill(cream);
        graphics.fill();
        graphics.setStroke(coffeeBrown);
        graphics.setLineWidth(4);
        graphics.stroke();

        graphics.setFill(coffeeBrown);
        graphics.fillOval(31, 38, 64, 15);
        graphics.setStroke(Color.web("#D7A77B"));
        graphics.setLineWidth(2);
        graphics.strokeOval(40, 41, 46, 8);

        graphics.setFill(Color.web("#D8B796"));
        graphics.fillRoundRect(28, 94, 70, 8, 4, 4);
        graphics.setStroke(coffeeBrown);
        graphics.setLineWidth(3);
        graphics.strokeRoundRect(28, 94, 70, 8, 4, 4);

        WritableImage icon = new WritableImage(128, 128);
        canvas.snapshot(null, icon);
        return icon;
    }

    private LoginScreen createLoginScreen(
            Stage stage,
            TableService tableService,
            Path tableFile,
            OrderStore orderStore,
            MenuStore menuStore
    ) {
        return new LoginScreen(authService, selectedRole -> {
            if (selectedRole == Role.WAITER) {
                setRootWithFade(stage.getScene(), createWaiterTablesScreen(
                        stage, tableService, tableFile, orderStore, menuStore
                ));
            } else if (selectedRole == Role.KITCHEN_BARISTA) {
                setRootWithFade(stage.getScene(), new BaristaOrdersScreen(orderStore,
                        () -> {
                            authService.logout();
                            setRootWithFade(stage.getScene(),
                                    createLoginScreen(stage, tableService, tableFile, orderStore, menuStore)
                            );
                        }
                ));
            } else if (selectedRole == Role.ADMIN) {
                setRootWithFade(stage.getScene(), createAdminDashboard(
                        stage, tableService, tableFile, orderStore, menuStore
                ));
            }
        });
    }

    private AdminDashboardScreen createAdminDashboard(
            Stage stage,
            TableService tableService,
            Path tableFile,
            OrderStore orderStore,
            MenuStore menuStore
    ) {
        return new AdminDashboardScreen(
                () -> {
                    authService.logout();
                    setRootWithFade(stage.getScene(),
                            createLoginScreen(stage, tableService, tableFile, orderStore, menuStore)
                    );
                },
                module -> {
                    if (module.equals("products")) {
                        setRootWithFade(stage.getScene(), new ProductManagementScreen(menuStore,
                                () -> setRootWithFade(stage.getScene(),
                                        createAdminDashboard(
                                                stage, tableService, tableFile, orderStore, menuStore
                                        )
                                )
                        ));
                    } else if (module.equals("tables")) {
                        setRootWithFade(stage.getScene(), new TableManagementScreen(tableService, tableFile.toString(),
                                () -> setRootWithFade(stage.getScene(),
                                        createAdminDashboard(
                                                stage, tableService, tableFile, orderStore, menuStore
                                        )
                                )
                        ));
                    } else if (module.equals("daily-report")) {
                        setRootWithFade(stage.getScene(), new DailyReportScreen(
                                dailyReportService,
                                paymentFilePath,
                                resolveReportDirectory(),
                                () -> setRootWithFade(stage.getScene(),
                                        createAdminDashboard(
                                                stage, tableService, tableFile, orderStore, menuStore
                                        )
                                )
                        ));
                    } else if (module.equals("users")) {
                        setRootWithFade(stage.getScene(), new UserManagementScreen(authService,
                                () -> setRootWithFade(stage.getScene(),
                                        createAdminDashboard(
                                                stage, tableService, tableFile, orderStore, menuStore
                                        )
                                )
                        ));
                    }
                }
        );
    }

    private WaiterTablesScreen createWaiterTablesScreen(
            Stage stage,
            TableService tableService,
            Path tableFile,
            OrderStore orderStore,
            MenuStore menuStore
    ) {
        return new WaiterTablesScreen(
                tableService,
                orderStore,
                tableFile.toString(),
                () -> {
                    authService.logout();
                    setRootWithFade(stage.getScene(),
                            createLoginScreen(stage, tableService, tableFile, orderStore, menuStore)
                    );
                },
                tableNumber -> {
                    CafeTable table = tableService.findByTableNumber(tableNumber);
                    if (table == null) {
                        return;
                    }
                    setRootWithFade(stage.getScene(), new OrderEntryScreen(
                            tableNumber,
                            table.isOccupied(),
                            orderStore,
                            menuStore,
                            () -> orderStore.payTable(tableNumber),
                            () -> releaseTable(tableNumber, tableService, tableFile),
                            () -> setRootWithFade(stage.getScene(),
                                    createWaiterTablesScreen(
                                            stage, tableService, tableFile, orderStore, menuStore
                                    )
                            )
                    ));
                }
        );
    }

    private boolean releaseTable(
            int tableNumber,
            TableService tableService,
            Path tableFile
    ) {
        try {
            return tableService.setTableOccupiedAndSave(
                    tableNumber,
                    false,
                    tableFile.toString()
            );
        } catch (IOException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Masa boşaltılamadı");
            alert.setHeaderText("Masa durumu dosyaya yazılamadı.");
            alert.setContentText(exception.getMessage());
            alert.showAndWait();
            return false;
        }
    }

    private void setRootWithFade(Scene scene, Parent root) {
        root.setOpacity(0);
        scene.setRoot(root);
        FadeTransition fade = new FadeTransition(Duration.millis(180), root);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    private TableService createTableService(Path tableFile) {
        TableService tableService = new TableService(new CafeTableList());

        try {
            tableService.loadFromFile(tableFile.toString());
        } catch (IOException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Masa verileri yüklenemedi");
            alert.setHeaderText("Masa dosyası okunurken bir sorun oluştu.");
            alert.setContentText(exception.getMessage());
            alert.showAndWait();
        }

        return tableService;
    }

    private Path resolveTableFile() {
        Path fromProjectRoot = Path.of("data", "tables.txt").toAbsolutePath().normalize();
        if (Files.isDirectory(fromProjectRoot.getParent())) {
            return fromProjectRoot;
        }
        return Path.of("..", "data", "tables.txt").toAbsolutePath().normalize();
    }

    private Path resolveOrderFile() {
        Path fromProjectRoot = Path.of("data", "orders.txt").toAbsolutePath().normalize();
        if (Files.isDirectory(fromProjectRoot.getParent())) {
            return fromProjectRoot;
        }
        return Path.of("..", "data", "orders.txt").toAbsolutePath().normalize();
    }

    private Path resolvePaymentFile() {
        Path fromProjectRoot = Path.of("data", "payments.txt").toAbsolutePath().normalize();
        if (Files.isDirectory(fromProjectRoot.getParent())) {
            return fromProjectRoot;
        }
        return Path.of("..", "data", "payments.txt").toAbsolutePath().normalize();
    }

    private Path resolveReportDirectory() {
        Path fromProjectRoot = Path.of("data", "reports").toAbsolutePath().normalize();
        if (Files.isDirectory(fromProjectRoot.getParent())) {
            return fromProjectRoot;
        }
        return Path.of("..", "data", "reports").toAbsolutePath().normalize();
    }

    private Path resolveProductFile() {
        Path fromProjectRoot = Path.of("data", "products.txt").toAbsolutePath().normalize();
        if (Files.isDirectory(fromProjectRoot.getParent())) {
            return fromProjectRoot;
        }
        return Path.of("..", "data", "products.txt").toAbsolutePath().normalize();
    }

    private Path resolveUserFile() {
        Path fromProjectRoot = Path.of("data", "users.txt").toAbsolutePath().normalize();
        if (Files.isDirectory(fromProjectRoot.getParent())) {
            return fromProjectRoot;
        }
        return Path.of("..", "data", "users.txt").toAbsolutePath().normalize();
    }

}
