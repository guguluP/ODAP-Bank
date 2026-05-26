package com.odap.controller;

import com.odap.model.User;
import com.odap.util.ThemeManager;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.*;
import com.odap.controller.admin.AdminCustomersController;
import com.odap.controller.admin.AdminTransactionsController;
import com.odap.controller.admin.AdminLoansController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MainShellController {
    private static final Logger log = LoggerFactory.getLogger(MainShellController.class);

    @FXML private StackPane contentArea;
    @FXML private Label userBadge;
    @FXML private Label roleBadge;
    @FXML private Button themeToggle;
    @FXML private FontIcon themeIcon;
    @FXML private VBox sidebar;

    @FXML private Button navDashboard;
    @FXML private Button navAccounts;
    @FXML private Button navTransfer;
    @FXML private Button navBillPay;
    @FXML private Button navLoans;
    @FXML private Button navHistory;
    @FXML private Button navProfile;
    @FXML private Button navAdminCustomers;
    @FXML private Button navAdminTx;
    @FXML private Button navAdminLoans;

    private final Map<Button, String> navMap = new LinkedHashMap<>();
    private Button activeNav;
    private User currentUser;
    public static MainShellController instance;

    @FXML
    public void initialize() {
        instance = this;
        currentUser = com.odap.util.SessionManager.getInstance().getCurrentUser();
        if (contentArea.getScene() != null) {
            ThemeManager.getInstance().applyTheme(contentArea.getScene());
        }
        setupNav();
        setupUserBadge();
        setupThemeToggle();
        if (currentUser != null && "ADMIN".equals(currentUser.getRole())) {
            showAdminNav(true);
        }
        loadView("DashboardView.fxml", navDashboard);
    }

    private void setupNav() {
        navMap.put(navDashboard, "DashboardView.fxml");
        navMap.put(navAccounts, "AccountsView.fxml");
        navMap.put(navTransfer, "TransferView.fxml");
        navMap.put(navBillPay, "BillPayView.fxml");
        navMap.put(navLoans, "LoansView.fxml");
        navMap.put(navHistory, "HistoryView.fxml");
        navMap.put(navProfile, "ProfileView.fxml");
        navMap.put(navAdminCustomers, "AdminCustomersView.fxml");
        navMap.put(navAdminTx, "AdminTransactionsView.fxml");
        navMap.put(navAdminLoans, "AdminLoansView.fxml");

        for (Button b : navMap.keySet()) {
            addButtonFeedback(b);
            b.setOnAction(e -> {
                loadView(navMap.get(b), b);
            });
        }
    }

    private void addButtonFeedback(Button btn) {
        btn.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), btn);
            st.setFromX(1.0);
            st.setToX(0.95);
            st.setFromY(1.0);
            st.setToY(0.95);
            st.play();
        });
        btn.addEventHandler(MouseEvent.MOUSE_RELEASED, e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(120), btn);
            st.setFromX(0.95);
            st.setToX(1.0);
            st.setFromY(0.95);
            st.setToY(1.0);
            st.play();
        });
    }

    private void setupUserBadge() {
        if (currentUser != null) {
            userBadge.setText(currentUser.getFullName());
            roleBadge.setText(currentUser.getRole());
        }
    }

    private void setupThemeToggle() {
        updateThemeIcon();
        themeToggle.setOnAction(e -> animateThemeToggle());
    }

    private void animateThemeToggle() {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(150), contentArea.getScene().getRoot());
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.95);
        
        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(150), contentArea.getScene().getRoot());
        scaleOut.setFromX(1.0);
        scaleOut.setToX(1.02);
        scaleOut.setFromY(1.0);
        scaleOut.setToY(1.02);
        
        ParallelTransition out = new ParallelTransition(fadeOut, scaleOut);
        out.setOnFinished(ev -> {
            ThemeManager.getInstance().toggleTheme(contentArea.getScene());
            updateThemeIcon();
            
            FadeTransition fadeIn = new FadeTransition(Duration.millis(200), contentArea.getScene().getRoot());
            fadeIn.setFromValue(0.95);
            fadeIn.setToValue(1.0);
            
            ScaleTransition scaleIn = new ScaleTransition(Duration.millis(200), contentArea.getScene().getRoot());
            scaleIn.setFromX(1.02);
            scaleIn.setToX(1.0);
            scaleIn.setFromY(1.02);
            scaleIn.setToY(1.0);
            
            new ParallelTransition(fadeIn, scaleIn).play();
        });
        out.play();
    }

    private void updateThemeIcon() {
        boolean dark = ThemeManager.getInstance().isDark();
        themeIcon.setIconLiteral(dark ? "fas-moon" : "fas-sun");
    }

    private void showAdminNav(boolean show) {
        navAdminCustomers.setVisible(show);
        navAdminCustomers.setManaged(show);
        navAdminTx.setVisible(show);
        navAdminTx.setManaged(show);
        navAdminLoans.setVisible(show);
        navAdminLoans.setManaged(show);
    }

    public void loadView(String fxml, Button navBtn) {
        try {
            if (activeNav != null) activeNav.getStyleClass().remove("active");
            if (navBtn != null) {
                navBtn.getStyleClass().add("active");
                activeNav = navBtn;
            }
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxml));
            Node view = loader.load();
            contentArea.getChildren().setAll(view);   // Add view first so user sees something even if controller setup fails

            Object ctrl = loader.getController();
            try {
                if (ctrl instanceof DashboardController) ((DashboardController) ctrl).setUser(currentUser);
                if (ctrl instanceof AccountsController) ((AccountsController) ctrl).setUser(currentUser);
                if (ctrl instanceof TransferController) ((TransferController) ctrl).setUser(currentUser);
                if (ctrl instanceof BillPayController) ((BillPayController) ctrl).setUser(currentUser);
                if (ctrl instanceof LoansController) ((LoansController) ctrl).setUser(currentUser);
                if (ctrl instanceof HistoryController) ((HistoryController) ctrl).setUser(currentUser);
                if (ctrl instanceof ProfileController) ((ProfileController) ctrl).setUser(currentUser);
                if (ctrl instanceof AdminCustomersController) ((AdminCustomersController) ctrl).setUser(currentUser);
                if (ctrl instanceof AdminTransactionsController) ((AdminTransactionsController) ctrl).setUser(currentUser);
                if (ctrl instanceof AdminLoansController) ((AdminLoansController) ctrl).setUser(currentUser);
            } catch (Exception setupEx) {
                log.warn("Controller setup failed for {}: {}", fxml, setupEx.getMessage());
            }

            // Magic slide + fade transition
            view.setTranslateX(28);
            view.setOpacity(0);

            FadeTransition fade = new FadeTransition(Duration.millis(220), view);
            fade.setFromValue(0);
            fade.setToValue(1);

            TranslateTransition slide = new TranslateTransition(Duration.millis(260), view);
            slide.setFromX(28);
            slide.setToX(0);

            ParallelTransition magic = new ParallelTransition(fade, slide);
            magic.play();
        } catch (Exception ex) {
            log.error("Failed to load view: {}", fxml, ex);
            // Show visible error instead of silent failure
            Label errorLabel = new Label("Failed to load " + fxml + "\n\n" + ex.getMessage());
            errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 14px;");
            errorLabel.setWrapText(true);
            contentArea.getChildren().setAll(errorLabel);
        }
    }

    @FXML private void showDashboard() { loadView("DashboardView.fxml", navDashboard); }
    @FXML private void showAccounts() { loadView("AccountsView.fxml", navAccounts); }
    @FXML private void showTransfer() { loadView("TransferView.fxml", navTransfer); }
    @FXML private void showBillPay() { loadView("BillPayView.fxml", navBillPay); }
    @FXML private void showLoans() { loadView("LoansView.fxml", navLoans); }
    @FXML private void showHistory() { loadView("HistoryView.fxml", navHistory); }
    @FXML private void showProfile() { loadView("ProfileView.fxml", navProfile); }
    @FXML private void showAdminCustomers() { loadView("AdminCustomersView.fxml", navAdminCustomers); }
    @FXML private void showAdminTransactions() { loadView("AdminTransactionsView.fxml", navAdminTx); }
    @FXML private void showAdminLoans() { loadView("AdminLoansView.fxml", navAdminLoans); }

    @FXML
    private void toggleTheme() {
        ThemeManager.getInstance().toggleTheme(contentArea.getScene());
        updateThemeIcon();
    }

    @FXML
    private void logout() {
        com.odap.util.SessionManager.getInstance().clear();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/LoginView.fxml"));
            Parent login = loader.load();
            Scene scene = new Scene(login, 1100, 680);
            ThemeManager.getInstance().applyTheme(scene);
            ThemeManager.getInstance().loadAdditionalStylesheet(scene, "/css/login.css");
            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        } catch (Exception e) { log.error("Logout failed", e); }
    }
}
