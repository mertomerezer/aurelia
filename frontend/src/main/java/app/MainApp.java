package app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.CafeTable;
import service.TableService;
import structures.CafeTableList;
import screens.LoginScreen;
import screens.WaiterTablesScreen;


public class MainApp extends Application {
    @Override
    public void start(Stage stage) {
        TableService tableService = createTableService();
        LoginScreen loginScreen = createLoginScreen(stage, tableService);
        Scene scene = new Scene(loginScreen, 1000, 680);
        scene.getStylesheets().add(getClass().getResource("/styles/app.css").toExternalForm());
        stage.setTitle("Aurelia Roastery");
        stage.setMinWidth(800);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    private LoginScreen createLoginScreen(Stage stage, TableService tableService) {
        return new LoginScreen(selectedRole -> {
            if (selectedRole.startsWith("Garson")) {
                stage.getScene().setRoot(new WaiterTablesScreen(
                        tableService,
                        () -> stage.getScene().setRoot(createLoginScreen(stage, tableService))
                ));
            }
        });
    }

    private TableService createTableService() {
        CafeTableList tableList = new CafeTableList();
        for (int tableNumber = 1; tableNumber <= 12; tableNumber++) {
            boolean occupied = tableNumber == 2 || tableNumber == 5
                    || tableNumber == 8 || tableNumber == 11;
            tableList.addTable(new CafeTable(tableNumber, occupied));
        }
        return new TableService(tableList);
    }

}
