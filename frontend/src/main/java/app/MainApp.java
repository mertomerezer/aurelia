package app;

import app.orders.OrderStore;
import app.menu.MenuStore;
import javafx.application.Application;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.Scene;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import model.CafeTable;
import service.TableService;
import service.OrderService;
import service.ProductService;
import service.AuthService;
import persistence.UserFileStore;
import structures.CafeTableList;
import structures.UserLinkedList;
import screens.LoginScreen;
import screens.OrderEntryScreen;
import screens.WaiterTablesScreen;
import screens.BaristaOrdersScreen;
import screens.AdminDashboardScreen;
import screens.ProductManagementScreen;
import screens.TableManagementScreen;
import screens.DailyReportScreen;
import screens.UserManagementScreen;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;


public class MainApp extends Application {
    private AuthService authService;

    @Override
    public void start(Stage stage) {
        Path tableFile = resolveTableFile();
        TableService tableService = createTableService(tableFile);
        OrderStore orderStore = new OrderStore(new OrderService(), resolveOrderFile().toString());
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
            if (selectedRole.equalsIgnoreCase("Garson")) {
                stage.getScene().setRoot(createWaiterTablesScreen(
                        stage, tableService, tableFile, orderStore, menuStore
                ));
            } else if (selectedRole.equalsIgnoreCase("Barista")) {
                stage.getScene().setRoot(new BaristaOrdersScreen(orderStore,
                        () -> {
                            authService.logout();
                            stage.getScene().setRoot(
                                    createLoginScreen(stage, tableService, tableFile, orderStore, menuStore)
                            );
                        }
                ));
            } else if (selectedRole.equalsIgnoreCase("Admin")) {
                stage.getScene().setRoot(createAdminDashboard(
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
                    stage.getScene().setRoot(
                            createLoginScreen(stage, tableService, tableFile, orderStore, menuStore)
                    );
                },
                module -> {
                    if (module.equals("products")) {
                        stage.getScene().setRoot(new ProductManagementScreen(menuStore,
                                () -> stage.getScene().setRoot(
                                        createAdminDashboard(
                                                stage, tableService, tableFile, orderStore, menuStore
                                        )
                                )
                        ));
                    } else if (module.equals("tables")) {
                        stage.getScene().setRoot(new TableManagementScreen(tableService, tableFile.toString(),
                                () -> stage.getScene().setRoot(
                                        createAdminDashboard(
                                                stage, tableService, tableFile, orderStore, menuStore
                                        )
                                )
                        ));
                    } else if (module.equals("daily-report")) {
                        stage.getScene().setRoot(new DailyReportScreen(
                                () -> stage.getScene().setRoot(
                                        createAdminDashboard(
                                                stage, tableService, tableFile, orderStore, menuStore
                                        )
                                )
                        ));
                    } else if (module.equals("users")) {
                        stage.getScene().setRoot(new UserManagementScreen(authService,
                                () -> stage.getScene().setRoot(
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
                    stage.getScene().setRoot(
                            createLoginScreen(stage, tableService, tableFile, orderStore, menuStore)
                    );
                },
                tableNumber -> {
                    CafeTable table = tableService.findByTableNumber(tableNumber);
                    if (table == null) {
                        return;
                    }
                    stage.getScene().setRoot(new OrderEntryScreen(
                            tableNumber,
                            table.isOccupied(),
                            orderStore,
                            menuStore,
                            () -> true,
                            () -> completePayment(tableNumber, tableService, tableFile, orderStore),
                            () -> stage.getScene().setRoot(
                                    createWaiterTablesScreen(
                                            stage, tableService, tableFile, orderStore, menuStore
                                    )
                            )
                    ));
                }
        );
    }

    private boolean completePayment(
            int tableNumber,
            TableService tableService,
            Path tableFile,
            OrderStore orderStore
    ) {
        try {
            boolean saved = tableService.setTableOccupiedAndSave(
                    tableNumber,
                    false,
                    tableFile.toString()
            );
            if (saved) {
                orderStore.clearTableOrders(tableNumber);
            }
            return saved;
        } catch (IOException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Masa boşaltılamadı");
            alert.setHeaderText("Masa durumu dosyaya yazılamadı.");
            alert.setContentText(exception.getMessage());
            alert.showAndWait();
            return false;
        }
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
