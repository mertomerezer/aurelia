package screens;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.Locale;
import java.util.Objects;

/** Admin kullanıcı ve rol yönetimi için geçici arayüz prototipi. */
public class UserManagementScreen extends BorderPane {

    private static final String[] ROLES = {"Admin", "Garson", "Barista"};
    private final ObservableList<UserRow> users = FXCollections.observableArrayList(
            new UserRow("Ayşe Demir", "ayse.demir", "Admin"),
            new UserRow("Mert Yılmaz", "mert.yilmaz", "Garson"),
            new UserRow("Elif Kaya", "elif.kaya", "Barista")
    );
    private final VBox userList = new VBox(10);
    private final TextField searchField = new TextField();

    public UserManagementScreen(Runnable onBack) {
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

        Label title = new Label("Kullanıcı ve roller");
        title.getStyleClass().add("admin-title");
        Label description = new Label("Çalışan hesaplarını ve uygulamadaki rollerini yönet.");
        description.getStyleClass().add("admin-description");

        searchField.setPromptText("Ad, kullanıcı adı veya rol ara...");
        searchField.getStyleClass().add("product-search");
        searchField.textProperty().addListener((observable, oldValue, newValue) -> renderUsers());

        Button addButton = new Button("+ Kullanıcı ekle");
        addButton.getStyleClass().add("admin-add-button");
        addButton.setOnAction(event -> showUserDialog(null));
        HBox toolbar = new HBox(12, searchField, addButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        userList.setFillWidth(true);
        ScrollPane scroll = new ScrollPane(userList);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("barista-ticket-scroll");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox content = new VBox(14, title, description, toolbar, scroll);
        content.setFillWidth(true);
        content.setMaxWidth(1280);
        setCenter(content);
        renderUsers();
    }

    private void renderUsers() {
        userList.getChildren().clear();
        String query = searchField.getText() == null ? ""
                : searchField.getText().trim().toLowerCase(Locale.forLanguageTag("tr-TR"));
        users.stream()
                .filter(user -> query.isEmpty()
                        || user.displayName.toLowerCase(Locale.forLanguageTag("tr-TR")).contains(query)
                        || user.username.toLowerCase(Locale.forLanguageTag("tr-TR")).contains(query)
                        || user.role.toLowerCase(Locale.forLanguageTag("tr-TR")).contains(query))
                .map(this::createUserRow)
                .forEach(userList.getChildren()::add);
        if (userList.getChildren().isEmpty()) {
            Label empty = new Label("Aramayla eşleşen kullanıcı bulunamadı.");
            empty.getStyleClass().add("admin-description");
            userList.getChildren().add(empty);
        }
    }

    private HBox createUserRow(UserRow user) {
        Label name = new Label(user.displayName);
        name.getStyleClass().add("admin-product-name");
        Label username = new Label("@" + user.username);
        username.getStyleClass().add("admin-product-category");
        VBox identity = new VBox(4, name, username);
        Label role = new Label(user.role);
        role.getStyleClass().addAll("admin-user-role", roleStyle(user.role));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button editButton = new Button("Düzenle");
        editButton.getStyleClass().add("admin-row-button");
        editButton.setOnAction(event -> showUserDialog(user));
        Button deleteButton = new Button("Sil");
        deleteButton.getStyleClass().add("admin-delete-button");
        deleteButton.setOnAction(event -> confirmDelete(user));

        HBox row = new HBox(14, identity, spacer, role, editButton, deleteButton);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("admin-product-row");
        return row;
    }

    private void showUserDialog(UserRow existing) {
        boolean editing = existing != null;
        Dialog<UserDraft> dialog = new Dialog<>();
        dialog.setTitle(editing ? "Kullanıcıyı düzenle" : "Kullanıcı ekle");
        dialog.setHeaderText(editing ? "Hesap bilgilerini ve rolünü güncelle." : "Yeni çalışan hesabı oluştur.");
        ButtonType cancelButton = new ButtonType("Vazgeç", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, cancelButton);

        TextField displayNameField = new TextField(editing ? existing.displayName : "");
        displayNameField.setPromptText("Ad soyad");
        displayNameField.getStyleClass().add("input-field");
        TextField usernameField = new TextField(editing ? existing.username : "");
        usernameField.setPromptText("Kullanıcı adı");
        usernameField.getStyleClass().add("input-field");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText(editing ? "Değiştirmek için yeni şifre gir" : "İlk şifre");
        passwordField.getStyleClass().add("input-field");
        TextField visiblePasswordField = new TextField();
        visiblePasswordField.setPromptText(passwordField.getPromptText());
        visiblePasswordField.getStyleClass().add("input-field");
        visiblePasswordField.setVisible(false);
        visiblePasswordField.setManaged(false);
        passwordField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!visiblePasswordField.getText().equals(newValue)) visiblePasswordField.setText(newValue);
        });
        visiblePasswordField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!passwordField.getText().equals(newValue)) passwordField.setText(newValue);
        });
        StackPane passwordInput = new StackPane(passwordField, visiblePasswordField);
        Button togglePasswordButton = new Button("Göster");
        togglePasswordButton.getStyleClass().add("password-toggle-text");
        togglePasswordButton.setAccessibleText("Şifreyi göster veya gizle");
        togglePasswordButton.setOnAction(event -> {
            boolean showPassword = !visiblePasswordField.isVisible();
            visiblePasswordField.setVisible(showPassword);
            visiblePasswordField.setManaged(showPassword);
            passwordField.setVisible(!showPassword);
            passwordField.setManaged(!showPassword);
            togglePasswordButton.setText(showPassword ? "Gizle" : "Göster");
        });
        HBox passwordRow = new HBox(8, passwordInput, togglePasswordButton);
        passwordRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(passwordInput, Priority.ALWAYS);
        ComboBox<String> roleBox = new ComboBox<>(FXCollections.observableArrayList(ROLES));
        roleBox.setMaxWidth(Double.MAX_VALUE);
        roleBox.setValue(editing ? existing.role : ROLES[1]);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.add(new Label("Ad soyad"), 0, 0);
        form.add(displayNameField, 1, 0);
        form.add(new Label("Kullanıcı adı"), 0, 1);
        form.add(usernameField, 1, 1);
        int roleRow = 2;
        form.add(new Label(editing ? "Yeni şifre" : "İlk şifre"), 0, 2);
        form.add(passwordRow, 1, 2);
        roleRow = 3;
        form.add(new Label("Rol"), 0, roleRow);
        form.add(roleBox, 1, roleRow);
        GridPane.setHgrow(displayNameField, Priority.ALWAYS);
        GridPane.setHgrow(usernameField, Priority.ALWAYS);
        GridPane.setHgrow(roleBox, Priority.ALWAYS);
        dialog.getDialogPane().setContent(form);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        saveButton.setText(editing ? "Kaydet" : "Ekle");
        saveButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String username = usernameField.getText().trim();
            boolean missingRequired = displayNameField.getText().isBlank()
                    || username.isBlank() || roleBox.getValue() == null
                    || (!editing && passwordField.getText().isBlank());
            boolean duplicateUsername = users.stream().anyMatch(user -> user != existing
                    && user.username.equalsIgnoreCase(username));
            if (missingRequired || duplicateUsername) {
                Alert warning = new Alert(Alert.AlertType.WARNING);
                warning.setTitle("Kullanıcı bilgilerini kontrol et");
                warning.setHeaderText(duplicateUsername
                        ? "Bu kullanıcı adı zaten kullanılıyor."
                        : "Gerekli alanları doldur.");
                warning.setContentText(editing
                        ? "Ad, kullanıcı adı ve rol gerekli. Şifreyi değiştirmek isteğe bağlı."
                        : "Ad, kullanıcı adı, rol ve ilk şifre gerekli.");
                warning.showAndWait();
                event.consume();
            }
        });
        dialog.setResultConverter(button -> button == ButtonType.OK
                ? new UserDraft(displayNameField.getText().trim(), usernameField.getText().trim(),
                        passwordField.getText(), roleBox.getValue())
                : null);

        dialog.showAndWait().ifPresent(saved -> {
            if (editing) {
                existing.displayName = saved.displayName;
                existing.username = saved.username;
                existing.role = saved.role;
            } else {
                users.add(new UserRow(saved.displayName, saved.username, saved.role));
            }
            renderUsers();
        });
    }

    private void confirmDelete(UserRow user) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Kullanıcıyı sil");
        confirmation.setHeaderText(user.displayName + " silinsin mi?");
        confirmation.setContentText("Bu prototipte kullanıcı geçici listeden kaldırılacak.");
        ButtonType deleteButton = new ButtonType("Sil");
        confirmation.getButtonTypes().setAll(deleteButton, new ButtonType("Vazgeç"));
        if (confirmation.showAndWait().filter(deleteButton::equals).isPresent()) {
            users.remove(user);
            renderUsers();
        }
    }

    private String roleStyle(String role) {
        return switch (role) {
            case "Admin" -> "admin-user-role-admin";
            case "Garson" -> "admin-user-role-waiter";
            default -> "admin-user-role-barista";
        };
    }

    private record UserDraft(String displayName, String username, String password, String role) {
    }

    private static final class UserRow {
        private String displayName;
        private String username;
        private String role;

        private UserRow(String displayName, String username, String role) {
            this.displayName = displayName;
            this.username = username;
            this.role = role;
        }
    }
}
