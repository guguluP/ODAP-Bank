package com.odap.controller;

import com.odap.model.User;
import com.odap.service.AuthService;
import com.odap.util.ThemeManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.controlsfx.control.Notifications;

public class ProfileController {
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField oldPass;
    @FXML private PasswordField newPass;
    @FXML private Label passStatus;

    private User user;
    private final AuthService auth = new AuthService();

    public void setUser(User u) { this.user = u; refresh(); }

    @FXML public void initialize() {
        if (nameField != null && nameField.getScene() != null) {
            ThemeManager.getInstance().loadAdditionalStylesheet(nameField.getScene(), "/css/profile.css");
        }
    }

    public void refresh() {
        if (user == null) return;
        if (nameField != null) nameField.setText(user.getFullName() != null ? user.getFullName() : "");
        if (emailField != null) emailField.setText(user.getEmail() != null ? user.getEmail() : "");
    }

    @FXML private void saveProfile() {
        if (user == null || nameField == null || emailField == null) return;
        user.setFullName(nameField.getText());
        user.setEmail(emailField.getText());
        if (auth.updateProfile(user)) {
            Notifications.create().title("Saved").text("Profile updated").showInformation();
        } else {
            Notifications.create().title("Error").text("Failed to update profile").showError();
        }
    }

    @FXML private void changePass() {
        if (user == null || oldPass == null || newPass == null || passStatus == null) return;
        boolean ok = auth.changePassword(user.getId(), oldPass.getText(), newPass.getText());
        if (ok) {
            Notifications.create().title("Success").text("Password changed").showInformation();
            oldPass.clear();
            newPass.clear();
        } else {
            passStatus.setText("Current password incorrect");
        }
    }
}
