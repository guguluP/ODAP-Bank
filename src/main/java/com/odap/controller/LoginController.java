package com.odap.controller;

import com.odap.model.User;
import com.odap.service.AuthService;
import com.odap.util.ThemeManager;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.controlsfx.control.Notifications;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoginController {
    private static final Logger log = LoggerFactory.getLogger(LoginController.class);

    @FXML private HBox root;
    @FXML private VBox leftPanel;
    @FXML private VBox rightPanel;
    @FXML private org.kordamp.ikonli.javafx.FontIcon heroIcon;
    @FXML private Label titleLabel;
    @FXML private Label subtitleLabel;
    @FXML private VBox formBox;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private Label errorLabel;
    @FXML private Button primaryBtn;
    @FXML private Hyperlink switchModeLink;

    private final AuthService auth = new AuthService();
    private boolean registerMode = false;

    @FXML
    public void initialize() {
        updateModeUI();
        startHeroBreathing();
    }

    private void startHeroBreathing() {
        if (heroIcon == null) return;
        ScaleTransition breathe = new ScaleTransition(javafx.util.Duration.millis(2400), heroIcon);
        breathe.setFromX(1.0);
        breathe.setFromY(1.0);
        breathe.setToX(1.065);
        breathe.setToY(1.065);
        breathe.setAutoReverse(true);
        breathe.setCycleCount(Timeline.INDEFINITE);
        breathe.play();
    }

    @FXML
    private void toggleMode() {
        registerMode = !registerMode;
        updateModeUI();
    }

    private void updateModeUI() {
        if (registerMode) {
            titleLabel.setText("Create Account");
            subtitleLabel.setText("Join ODAP Bank in seconds");
            primaryBtn.setText("Register");
            switchModeLink.setText("Already have an account? Sign in");
            fullNameField.setVisible(true);
            fullNameField.setManaged(true);
            emailField.setVisible(true);
            emailField.setManaged(true);
        } else {
            titleLabel.setText("Welcome Back");
            subtitleLabel.setText("Sign in to access your accounts");
            primaryBtn.setText("Sign In");
            switchModeLink.setText("Need an account? Create one");
            fullNameField.setVisible(false);
            fullNameField.setManaged(false);
            emailField.setVisible(false);
            emailField.setManaged(false);
        }
        errorLabel.setVisible(false);
    }

    @FXML
    private void onPrimaryAction() {
        errorLabel.setVisible(false);
        String user = usernameField.getText().trim();
        String pass = passwordField.getText();
        if (registerMode) {
            String name = fullNameField.getText().trim();
            String mail = emailField.getText().trim();
            if (name.isEmpty() || pass.length() < 4) {
                showError("Please fill all fields (min 4 char pass)");
                return;
            }
            if (!mail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                showError("Please enter a valid email address");
                return;
            }
            User u = auth.register(name, mail, pass);
            if (u != null) {
                Notifications.create().title("Welcome").text("Account created. You can now sign in.").showInformation();
                registerMode = false;
                updateModeUI();
                usernameField.setText(u.getUsername());
                passwordField.clear();
            } else {
                showError("Registration failed. The username may already be taken or there was a database error.");
            }
        } else {
            if (user.isEmpty() || pass.isEmpty()) {
                showError("Enter username and password");
                return;
            }
            if (com.odap.util.ErrorHandler.isLoginLocked(user)) {
                long secs = com.odap.util.ErrorHandler.getRemainingLockoutSeconds(user);
                showError("Account locked. Try again in " + (secs / 60) + " minutes");
                return;
            }
            User u = auth.login(user, pass);
            if (u != null) {
                com.odap.util.SessionManager.getInstance().setCurrentUser(u);
                loadMainShell();
            } else {
                showError("Invalid credentials");
            }
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }

    private void loadMainShell() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MainShell.fxml"));
            Parent shell = loader.load();
            Scene scene = new Scene(shell, 1280, 800);
            ThemeManager.getInstance().applyTheme(scene);
            ThemeManager.getInstance().loadAdditionalStylesheet(scene, "/css/shell.css");

            Stage stage = (Stage) root.getScene().getWindow();
            FadeTransition ft = new FadeTransition(Duration.millis(180), shell);
            ft.setFromValue(0.0);
            ft.setToValue(1.0);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
            ft.play();
        } catch (Exception e) {
            log.error("Failed to load main shell", e);
            showError("Failed to load main application");
        }
    }
}
