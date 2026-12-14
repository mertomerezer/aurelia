package app.screens;

import app.ui.EmptyState;
import app.ui.EscapeBackHandler;
import model.Role;
import model.User;
import service.AuthService;
import service.UserSummary;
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
import java.io.IOException;

public class UserManagementScreen extends BorderPane {

    private static final String[] ROLES = {"Admin", "Garson", "Barista"};
    private final AuthService authService;
    private final VBox userList = new VBox(10);
    private final TextField searchField = new TextField();

    public UserManagementScreen(AuthService authService, Runnable onBack) {
        this.authService = Objects.requireNonNull(authService, "authService");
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
        UserSummary[] users;
        try {
            users = authService.listUsers();
        } catch (SecurityException exception) {
            showError("Kullanıcıları görüntüleme yetkin yok.", exception.getMessage());
            return;
        }
        for (UserSummary summary : users) {
            UserRow user = toUserRow(summary);
            if (query.isEmpty()
                    || user.displayName.toLowerCase(Locale.forLanguageTag("tr-TR")).contains(query)
                    || user.username.toLowerCase(Locale.forLanguageTag("tr-TR")).contains(query)
                    || user.role.toLowerCase(Locale.forLanguageTag("tr-TR")).contains(query)) {
                userList.getChildren().add(createUserRow(user));
            }
        }
        if (userList.getChildren().isEmpty()) {
            VBox empty = query.isEmpty()
                    ? EmptyState.create("Henüz kullanıcı yok", "Garson veya barista hesabı ekleyebilirsin.")
                    : EmptyState.create("Kullanıcı bulunamadı", "Başka bir ad, kullanıcı adı veya rol dene.");
            empty.getStyleClass().add("admin-empty-state");
            userList.getChildren().add(empty);
        }
    }

    private HBox createUserRow(UserRow user) {
        Label name = new Label(user.displayName);
        name.getStyleClass().add("admin-product-name");
        name.setWrapText(true);
        name.setMaxWidth(260);
        Label username = new Label("@" + user.username);
        username.getStyleClass().add("admin-product-category");
        username.setWrapText(true);
        username.setMaxWidth(260);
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
        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll(ROLES);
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
            boolean duplicateUsername = false;
            for (UserSummary current : authService.listUsers()) {
                if ((existing == null || current.getUserId() != existing.id)
                        && current.getUsername().equalsIgnoreCase(username)) {
                    duplicateUsername = true;
                    break;
                }
            }
            boolean changingOwnRole = editing && authService.getCurrentUser() != null
                    && authService.getCurrentUser().getUserId() == existing.id
                    && roleBox.getValue() != null && !roleBox.getValue().equals(existing.role);
            if (missingRequired || duplicateUsername || changingOwnRole) {
                Alert warning = new Alert(Alert.AlertType.WARNING);
                warning.setTitle("Kullanıcı bilgilerini kontrol et");
                warning.setHeaderText(duplicateUsername
                        ? "Bu kullanıcı adı zaten kullanılıyor."
                        : changingOwnRole ? "Kendi rolünü bu ekrandan değiştiremezsin."
                        : "Gerekli alanları doldur.");
                warning.setContentText(changingOwnRole
                        ? "Diğer hesap bilgilerini ve şifreni yine de güncelleyebilirsin."
                        : editing ? "Ad, kullanıcı adı ve rol gerekli. Şifreyi değiştirmek isteğe bağlı."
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
            try {
                Role role = toRole(saved.role);
                boolean stored = editing
                        ? authService.updateUser(existing.id, saved.username, saved.displayName, saved.password, role)
                        : authService.addUser(new User(nextUserId(), saved.username, saved.displayName, saved.password, role));
                if (!stored) {
                    showError("Kullanıcı kaydedilemedi.", "Bilgileri ve kullanıcı dosyasını kontrol edip tekrar dene.");
                }
            } catch (IOException | IllegalArgumentException exception) {
                showError("Kullanıcı kaydedilemedi.", exception.getMessage());
            }
            renderUsers();
        });
    }

    private void confirmDelete(UserRow user) {
        if (authService.getCurrentUser() != null
                && authService.getCurrentUser().getUserId() == user.id) {
            showError("Kendi hesabını silemezsin.", "Başka bir admin hesabıyla giriş yapıp bu hesabı silebilirsin.");
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Kullanıcıyı sil");
        confirmation.setHeaderText(user.displayName + " silinsin mi?");
        confirmation.setContentText("Kullanıcı kalıcı olarak users.txt dosyasından kaldırılacak.");
        ButtonType deleteButton = new ButtonType("Sil");
        confirmation.getButtonTypes().setAll(deleteButton, new ButtonType("Vazgeç"));
        if (confirmation.showAndWait().filter(deleteButton::equals).isPresent()) {
            try {
                if (!authService.deleteUser(user.id)) {
                    showError("Kullanıcı silinemedi.", "İşlem için admin yetkisi gerekli.");
                }
            } catch (IOException exception) {
                showError("Kullanıcı silinemedi.", exception.getMessage());
            }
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

    private UserRow toUserRow(UserSummary summary) {
        return new UserRow(summary.getUserId(), summary.getDisplayName(), summary.getUsername(),
                roleLabel(summary.getRole()));
    }

    private Role toRole(String label) {
        return switch (label) {
            case "Admin" -> Role.ADMIN;
            case "Garson" -> Role.WAITER;
            case "Barista" -> Role.KITCHEN_BARISTA;
            default -> throw new IllegalArgumentException("Geçersiz kullanıcı rolü.");
        };
    }

    private String roleLabel(Role role) {
        return switch (role) {
            case ADMIN -> "Admin";
            case WAITER -> "Garson";
            case KITCHEN_BARISTA -> "Barista";
        };
    }

    private int nextUserId() {
        int nextId = 1;
        for (UserSummary user : authService.listUsers()) {
            if (user.getUserId() >= nextId) nextId = user.getUserId() + 1;
        }
        return nextId;
    }

    private void showError(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Kullanıcı işlemi başarısız");
        alert.setHeaderText(header);
        alert.setContentText(message == null || message.isBlank()
                ? "Lütfen bilgileri kontrol edip tekrar dene." : message);
        alert.showAndWait();
    }

    private record UserDraft(String displayName, String username, String password, String role) {
    }

    private static final class UserRow {
        private final int id;
        private String displayName;
        private String username;
        private String role;

        private UserRow(int id, String displayName, String username, String role) {
            this.id = id;
            this.displayName = displayName;
            this.username = username;
            this.role = role;
        }
    }
}
