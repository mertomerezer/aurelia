package app;

import app.orders.OrderStore;
import app.menu.MenuStore;
import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.CafeTable;
import service.TableService;
import structures.CafeTableList;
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
    @Override
    public void start(Stage stage) {
        Path tableFile = resolveTableFile();
        TableService tableService = createTableService(tableFile);
        OrderStore orderStore = new OrderStore();
        MenuStore menuStore = new MenuStore();
        LoginScreen loginScreen = createLoginScreen(stage, tableService, tableFile, orderStore, menuStore);
        Scene scene = new Scene(loginScreen, 1000, 680);
        scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());
        stage.setTitle("Aurelia Roastery");
        stage.setMinWidth(800);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    private LoginScreen createLoginScreen(
            Stage stage,
            TableService tableService,
            Path tableFile,
            OrderStore orderStore,
            MenuStore menuStore
    ) {
        return new LoginScreen(selectedRole -> {
            if (selectedRole.equalsIgnoreCase("Garson")) {
                stage.getScene().setRoot(createWaiterTablesScreen(
                        stage, tableService, tableFile, orderStore, menuStore
                ));
            } else if (selectedRole.equalsIgnoreCase("Barista")) {
                stage.getScene().setRoot(new BaristaOrdersScreen(orderStore,
                        () -> stage.getScene().setRoot(
                                createLoginScreen(stage, tableService, tableFile, orderStore, menuStore)
                        )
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
                () -> stage.getScene().setRoot(
                        createLoginScreen(stage, tableService, tableFile, orderStore, menuStore)
                ),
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
                        stage.getScene().setRoot(new UserManagementScreen(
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
                () -> stage.getScene().setRoot(
                        createLoginScreen(stage, tableService, tableFile, orderStore, menuStore)
                ),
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

}
