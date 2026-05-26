package com.odap;

import com.odap.controller.LoginController;
import com.odap.controller.MainShellController;
import com.odap.util.DBManager;
import com.odap.util.ThemeManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.controlsfx.control.Notifications;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OdapBankApp extends Application {

    private static final Logger log = LoggerFactory.getLogger(OdapBankApp.class);

    @Override
    public void start(Stage primaryStage) {
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            log.error("Uncaught exception in thread {}", t.getName(), e);
            Notifications.create().title("Error").text("Unexpected error: " + e.getMessage()).showError();
        });

        try { DBManager.getConnection(); } catch (Exception e) { log.error("Failed to initialize database", e); Notifications.create().title("Error").text("Database initialization failed: " + e.getMessage()).showError(); return; }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/LoginView.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 1100, 680);
            ThemeManager.getInstance().applyTheme(scene);
            ThemeManager.getInstance().loadAdditionalStylesheet(scene, "/css/login.css");

            primaryStage.setTitle("ODAP Bank");
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (Exception e) {
            log.error("Failed to start OdapBankApp", e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
