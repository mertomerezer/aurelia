package app.screens;

import app.ui.BrandLogo;
import app.ui.HoverAnimator;
import model.Role;
import service.AuthResult;
import service.AuthService;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.animation.FillTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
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
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.ObjectProperty;
import javafx.util.Duration;
import java.util.Objects;
import java.util.Locale;
import java.util.function.Consumer;

public class LoginScreen extends StackPane {
    private FillTransition backgroundTransition;
    private FillTransition brandBackgroundTransition;
    private Timeline brandTextTransition;
    private final AuthService authService;

    public LoginScreen(AuthService authService, Consumer<Role> onLogin) {
        this.authService = Objects.requireNonNull(authService, "authService");
        Objects.requireNonNull(onLogin, "onLogin");
        Label brand = new Label("A U R E L I A");
        brand.getStyleClass().add("brand-name");
        brand.setTextFill(Color.web("#a77922"));
        Label brandSubtitle = new Label("R O A S T E R Y");
        brandSubtitle.getStyleClass().add("brand-subtitle");
        brandSubtitle.setTextFill(Color.web("#a77922"));
        VBox wordmark = new VBox(2, brand, brandSubtitle);
        wordmark.setAlignment(Pos.CENTER_LEFT);

        javafx.scene.image.ImageView emblem = BrandLogo.createEmblem(136);
        HBox brandContent = new HBox(18, emblem, wordmark);
        brandContent.setAlignment(Pos.CENTER);
        brandContent.setPadding(new Insets(14, 18, 14, 18));
        brandContent.setMaxWidth(Double.MAX_VALUE);
        Rectangle brandPanel = new Rectangle();
        brandPanel.setManaged(false);
        brandPanel.setMouseTransparent(true);
        brandPanel.setArcWidth(32);
        brandPanel.setArcHeight(32);
        brandPanel.setFill(Color.web("#f5ecd9"));
        brandPanel.widthProperty().bind(brandContent.widthProperty());
        brandPanel.heightProperty().bind(brandContent.heightProperty());
        StackPane brandLockup = new StackPane(brandPanel, brandContent);
        brandLockup.setAlignment(Pos.CENTER);
        brandLockup.setMaxWidth(Double.MAX_VALUE);
        brandLockup.getStyleClass().add("brand-lockup");
        ObjectProperty<Color> brandTextColor = new SimpleObjectProperty<>(Color.web("#a77922"));
        brandTextColor.addListener((observable, oldColor, newColor) -> {
            brand.setTextFill(newColor);
            brandSubtitle.setTextFill(newColor);
        });

        Label roleLabel = new Label("Rolünü seç");
        roleLabel.getStyleClass().add("field-label");

        ToggleGroup roleGroup = new ToggleGroup();
        ToggleButton adminRole = createRoleOption("ADMIN", "role-admin", roleGroup);
        ToggleButton waiterRole = createRoleOption("GARSON", "role-waiter", roleGroup);
        ToggleButton baristaRole = createRoleOption("BARISTA", "role-barista", roleGroup);
        HBox roleOptions = new HBox(12, adminRole, waiterRole, baristaRole);
        roleOptions.getStyleClass().add("role-options");

        Rectangle background = new Rectangle();
        background.widthProperty().bind(widthProperty());
        background.heightProperty().bind(heightProperty());
        background.setFill(Color.web("#f4e9c9"));

        adminRole.selectedProperty().addListener((observable, wasSelected, isSelected) -> {
            if (isSelected) {
                animateBackground(background, "#efe5c4");
                animateBrand(brandPanel, brandTextColor, "#f6efd9", "#a77922");
            }
        });
        waiterRole.selectedProperty().addListener((observable, wasSelected, isSelected) -> {
            if (isSelected) {
                animateBackground(background, "#e1ecdf");
                animateBrand(brandPanel, brandTextColor, "#edf4eb", "#64806c");
            }
        });
        baristaRole.selectedProperty().addListener((observable, wasSelected, isSelected) -> {
            if (isSelected) {
                animateBackground(background, "#f6eff8");
                animateBrand(brandPanel, brandTextColor, "#f6f0f7", "#ad829f");
            }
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
        HoverAnimator.install(loginButton, 1.015);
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
            String password = passwordField.getText();
            AuthResult result = authService.login(usernameField.getText(), password);
            if (result != AuthResult.SUCCESS) {
                loginMessage.setText(loginErrorMessage(result));
                return;
            }

            Role chosenRole = roleForSelection(selectedRole.getText());
            if (chosenRole == null || authService.getCurrentUser() == null
                    || authService.getCurrentUser().getRole() != chosenRole) {
                authService.logout();
                loginMessage.setText("Bu hesap seçilen role ait değil.");
                return;
            }

            loginMessage.setText("");
            onLogin.accept(chosenRole);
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

        StackPane iconLayer = new StackPane();
        iconLayer.setMouseTransparent(true);
        addCafeIcon(iconLayer, "coffee", Pos.TOP_LEFT, new Insets(76, 0, 0, 92), 2.4, -12);
        addCafeIcon(iconLayer, "toast", Pos.TOP_RIGHT, new Insets(88, 118, 0, 0), 2.2, 14);
        addCafeIcon(iconLayer, "cake", Pos.CENTER_LEFT, new Insets(0, 0, 4, 64), 2.5, -8);
        addCafeIcon(iconLayer, "cake", Pos.CENTER_RIGHT, new Insets(0, 68, 0, 0), 2.2, 10);
        addCafeIcon(iconLayer, "toast", Pos.BOTTOM_LEFT, new Insets(0, 0, 58, 148), 2.0, 12);
        addCafeIcon(iconLayer, "coffee", Pos.BOTTOM_RIGHT, new Insets(0, 104, 54, 0), 2.3, -10);

        getChildren().addAll(background, iconLayer, card);
        getStyleClass().add("login-page");
    }

    private String loginErrorMessage(AuthResult result) {
        return switch (result) {
            case EMPTY_CREDENTIALS -> "Kullanıcı adı ve şifreni gir.";
            case USER_NOT_FOUND -> authService.getLoadReport().getLoadedCount() == 0
                    ? "Kullanıcı yok. İlk admin kaydını data/users.txt dosyasına ekle."
                    : "Bu kullanıcı adı bulunamadı.";
            case WRONG_PASSWORD -> "Şifre yanlış, tekrar dene.";
            case SUCCESS -> "";
        };
    }

    private Role roleForSelection(String selectedRole) {
        if (selectedRole == null) {
            return null;
        }
        return switch (selectedRole.trim().toUpperCase(Locale.ROOT)) {
            case "ADMIN" -> Role.ADMIN;
            case "GARSON" -> Role.WAITER;
            case "BARISTA" -> Role.KITCHEN_BARISTA;
            default -> null;
        };
    }

    private void addCafeIcon(StackPane layer, String type, Pos position, Insets margin, double scale, double rotation) {
        String path = switch (type) {
            case "coffee" -> "M4 7h13v9a5 5 0 0 1-5 5H9a5 5 0 0 1-5-5V7zm13 2h2a3 3 0 0 1 0 6h-2M7 3c-1 1 1 1 0 2m5-2c-1 1 1 1 0 2M3 23h18";
            case "toast" -> "M5 21V9a7 7 0 0 1 14 0v12H5zm3-3h8M8 11a4 4 0 0 1 8 0";
            default -> "M3 20h18L12 5 3 20zm3-3h12M9 14h6M11 10h2";
        };
        SVGPath icon = new SVGPath();
        icon.setContent(path);
        icon.setFill(Color.TRANSPARENT);
        icon.setStroke(Color.web("#9a7152", 0.24));
        icon.setStrokeWidth(1.25);
        icon.setScaleX(scale);
        icon.setScaleY(scale);
        icon.setRotate(rotation);
        StackPane.setAlignment(icon, position);
        StackPane.setMargin(icon, margin);
        layer.getChildren().add(icon);
    }

    private ToggleButton createRoleOption(String role, String roleStyle, ToggleGroup group) {
        ToggleButton option = new ToggleButton(role);
        option.setToggleGroup(group);
        option.setMaxWidth(Double.MAX_VALUE);
        option.setMinWidth(0);
        option.setPrefWidth(0);
        option.setPrefHeight(66);
        option.setMinHeight(66);
        option.setMaxHeight(66);
        option.getStyleClass().addAll("role-option", roleStyle);
        HoverAnimator.install(option, 1.025);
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

    private void animateBrand(
            Rectangle brandPanel,
            ObjectProperty<Color> brandTextColor,
            String targetBackground,
            String targetText
    ) {
        if (brandBackgroundTransition != null) brandBackgroundTransition.stop();
        brandBackgroundTransition = new FillTransition(
                Duration.millis(450), brandPanel,
                (Color) brandPanel.getFill(), Color.web(targetBackground)
        );
        brandBackgroundTransition.play();

        if (brandTextTransition != null) brandTextTransition.stop();
        brandTextTransition = new Timeline(new KeyFrame(
                Duration.millis(450),
                new KeyValue(brandTextColor, Color.web(targetText), Interpolator.EASE_BOTH)
        ));
        brandTextTransition.play();
    }

    private void setLoginButtonRole(Button loginButton, String role) {
        loginButton.getStyleClass().removeAll("admin-login-button", "waiter-login-button", "barista-login-button");
        loginButton.getStyleClass().add(role + "-login-button");

        getStyleClass().removeAll("role-admin-selected", "role-waiter-selected", "role-barista-selected");
        getStyleClass().add("role-" + role + "-selected");
    }
}
