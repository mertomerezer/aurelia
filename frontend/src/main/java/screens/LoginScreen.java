package screens;

import javafx.geometry.Pos;
import javafx.animation.FillTransition;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.shape.SVGPath;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.Objects;
import java.util.function.Consumer;

public class LoginScreen extends StackPane {
    private FillTransition backgroundTransition;

    public LoginScreen(Consumer<String> onLogin) {
        Objects.requireNonNull(onLogin, "onLogin");
        Label brand = new Label("A U R E L I A");
        brand.getStyleClass().add("brand-name");
        Label brandSubtitle = new Label("R O A S T E R Y");
        brandSubtitle.getStyleClass().add("brand-subtitle");

        VBox brandLockup = new VBox(2, brand, brandSubtitle);
        brandLockup.setAlignment(Pos.CENTER);
        brandLockup.setMaxWidth(Double.MAX_VALUE);
        brandLockup.getStyleClass().add("brand-lockup");

        Label roleLabel = new Label("Rolünü seç");
        roleLabel.getStyleClass().add("field-label");

        ToggleGroup roleGroup = new ToggleGroup();
        ToggleButton adminRole = createRoleOption("Admin", "Yönetim", "role-admin", roleGroup);
        ToggleButton waiterRole = createRoleOption("Garson", "Masa ve sipariş", "role-waiter", roleGroup);
        ToggleButton baristaRole = createRoleOption("Barista", "Hazırlık", "role-barista", roleGroup);
        HBox roleOptions = new HBox(12, adminRole, waiterRole, baristaRole);
        roleOptions.getStyleClass().add("role-options");

        Rectangle background = new Rectangle();
        background.widthProperty().bind(widthProperty());
        background.heightProperty().bind(heightProperty());
        background.setFill(Color.web("#f4efe7"));

        adminRole.selectedProperty().addListener((observable, wasSelected, isSelected) -> {
            if (isSelected) animateBackground(background, "#eee2d4");
        });
        waiterRole.selectedProperty().addListener((observable, wasSelected, isSelected) -> {
            if (isSelected) animateBackground(background, "#e1ecdf");
        });
        baristaRole.selectedProperty().addListener((observable, wasSelected, isSelected) -> {
            if (isSelected) animateBackground(background, "#f6eff8");
        });

        Label usernameLabel = new Label("Kullanıcı adı");
        usernameLabel.getStyleClass().add("field-label");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Kullanıcı adını gir");
        usernameField.getStyleClass().add("input-field");

        Label passwordLabel = new Label("Şifre");
        passwordLabel.getStyleClass().add("field-label");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Şifreni gir");
        passwordField.getStyleClass().add("input-field");

        TextField visiblePasswordField = new TextField();
        visiblePasswordField.setPromptText("Şifreni gir");
        visiblePasswordField.getStyleClass().add("input-field");
        visiblePasswordField.setVisible(false);
        visiblePasswordField.setManaged(false);

        passwordField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!visiblePasswordField.getText().equals(newValue)) {
                visiblePasswordField.setText(newValue);
            }
        });
        visiblePasswordField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!passwordField.getText().equals(newValue)) {
                passwordField.setText(newValue);
            }
        });

        SVGPath eyeIcon = new SVGPath();
        eyeIcon.setContent("M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5C21.27 7.61 17 4.5 12 4.5zm0 12.5a5 5 0 1 1 0-10 5 5 0 0 1 0 10zm0-8a3 3 0 1 0 0 6 3 3 0 0 0 0-6z");
        eyeIcon.getStyleClass().add("password-eye-icon");
        Button togglePasswordButton = new Button();
        togglePasswordButton.setGraphic(eyeIcon);
        togglePasswordButton.getStyleClass().add("password-toggle");
        togglePasswordButton.setAccessibleText("Şifreyi göster veya gizle");
        togglePasswordButton.setOnAction(event -> {
            boolean showPassword = !visiblePasswordField.isVisible();
            visiblePasswordField.setVisible(showPassword);
            visiblePasswordField.setManaged(showPassword);
            passwordField.setVisible(!showPassword);
            passwordField.setManaged(!showPassword);
            (showPassword ? visiblePasswordField : passwordField).requestFocus();
        });

        StackPane passwordInput = new StackPane(passwordField, visiblePasswordField);
        passwordInput.getStyleClass().add("password-input");
        togglePasswordButton.getStyleClass().add("password-eye-container");
        StackPane.setAlignment(togglePasswordButton, Pos.CENTER_RIGHT);
        passwordInput.getChildren().add(togglePasswordButton);

        Button loginButton = new Button("Giriş yap");
        loginButton.getStyleClass().add("primary-button");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setDefaultButton(true);
        usernameField.setOnAction(event -> loginButton.fire());
        passwordField.setOnAction(event -> loginButton.fire());
        visiblePasswordField.setOnAction(event -> loginButton.fire());

        adminRole.selectedProperty().addListener((observable, wasSelected, isSelected) -> {
            if (isSelected) {
                setLoginButtonRole(loginButton, "admin");
            }
        });
        waiterRole.selectedProperty().addListener((observable, wasSelected, isSelected) -> {
            if (isSelected) {
                setLoginButtonRole(loginButton, "waiter");
            }
        });
        baristaRole.selectedProperty().addListener((observable, wasSelected, isSelected) -> {
            if (isSelected) {
                setLoginButtonRole(loginButton, "barista");
            }
        });

        Label loginMessage = new Label();
        loginMessage.getStyleClass().add("login-message");
        loginButton.setOnAction(event -> {
            ToggleButton selectedRole = (ToggleButton) roleGroup.getSelectedToggle();
            if (selectedRole == null) {
                loginMessage.setText("Devam etmek için rolünü seç.");
                return;
            }
            if (usernameField.getText().isBlank()
                    || passwordField.getText().isBlank() && visiblePasswordField.getText().isBlank()) {
                loginMessage.setText("Kullanıcı adı ve şifreni gir.");
                return;
            }
            loginMessage.setText("Giriş doğrulaması sonraki aşamada bağlanacak.");
            onLogin.accept(selectedRole.getText());
        });

        VBox card = new VBox(12,
                brandLockup,
                roleLabel,
                roleOptions,
                usernameLabel,
                usernameField,
                passwordLabel,
                passwordInput,
                loginButton,
                loginMessage
        );
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("login-card");

        getChildren().addAll(background, card);
        getStyleClass().add("login-page");
    }

    private ToggleButton createRoleOption(String role, String description, String roleStyle, ToggleGroup group) {
        ToggleButton option = new ToggleButton(role + "\n" + description);
        option.setToggleGroup(group);
        option.setMaxWidth(Double.MAX_VALUE);
        option.setPrefHeight(66);
        option.getStyleClass().addAll("role-option", roleStyle);
        HBox.setHgrow(option, javafx.scene.layout.Priority.ALWAYS);
        return option;
    }

    private void animateBackground(Rectangle background, String targetColor) {
        if (backgroundTransition != null) {
            backgroundTransition.stop();
        }
        backgroundTransition = new FillTransition(
                Duration.millis(450), background, (Color) background.getFill(), Color.web(targetColor)
        );
        backgroundTransition.play();
    }

    private void setLoginButtonRole(Button loginButton, String role) {
        loginButton.getStyleClass().removeAll("admin-login-button", "waiter-login-button", "barista-login-button");
        loginButton.getStyleClass().add(role + "-login-button");

        getStyleClass().removeAll("role-admin-selected", "role-waiter-selected", "role-barista-selected");
        getStyleClass().add("role-" + role + "-selected");
    }
}
