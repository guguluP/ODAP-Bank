package com.odap.controller;

import com.odap.model.Account;
import com.odap.model.User;
import com.odap.service.BankingService;
import com.odap.util.CurrencyUtil;
import com.odap.util.ThemeManager;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.controlsfx.control.Notifications;
import org.kordamp.ikonli.javafx.FontIcon;
import java.util.List;

public class AccountsController {
    @FXML private FlowPane cardsPane;
    @FXML private HBox newAccountBar;
    @FXML private ComboBox<String> accountTypeCombo;

    private User user;
    private final BankingService banking = new BankingService();

    public void setUser(User u) { this.user = u; refresh(); }

    @FXML public void initialize() {
        if (cardsPane.getScene() != null) {
            ThemeManager.getInstance().loadAdditionalStylesheet(cardsPane.getScene(), "/css/accounts.css");
        }
        accountTypeCombo.getItems().addAll("CHECKING", "SAVINGS");
        accountTypeCombo.getSelectionModel().selectFirst();
    }

    public void refresh() {
        cardsPane.getChildren().clear();
        if (user == null) return;

        List<Account> accs = banking.getAccountsForUser(user.getId());
        if (accs == null || accs.isEmpty()) {
            Label empty = new Label("No accounts found.\nYou can open new accounts below.");
            empty.setStyle("-fx-text-fill: #64748b; -fx-font-size: 14px;");
            empty.setAlignment(Pos.CENTER);
            cardsPane.getChildren().add(empty);
        } else {
            for (Account a : accs) {
                VBox card = new VBox(8);
                card.getStyleClass().add("account-card");
                card.setPrefWidth(280);
                card.setPrefHeight(160);
                card.setAlignment(Pos.TOP_LEFT);

                VBox header = new VBox();
                header.getStyleClass().add("account-header");
                header.setPrefHeight(48);
                header.setPadding(new javafx.geometry.Insets(8,12,0,12));

                FontIcon icon = new FontIcon("fas-credit-card");
                icon.setIconSize(22);
                icon.setIconColor(Color.WHITE);
                Label type = new Label(a.getAccountType() != null ? a.getAccountType() : "Account");
                type.setStyle("-fx-text-fill: white; -fx-font-weight: 600; -fx-font-size: 15px;");
                header.getChildren().addAll(icon, type);

                String accNum = a.getAccountNumber() != null ? a.getAccountNumber() : "0000";
                String masked = "•••• " + accNum.substring(Math.max(0, accNum.length() - 4));
                Label num = new Label(masked);
                num.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

                Label bal = new Label(CurrencyUtil.format(a.getBalance()));
                bal.setStyle("-fx-font-size: 22px; -fx-font-weight: 700; -fx-text-fill: #0F172A;");

                card.getChildren().addAll(header, num, bal);
                cardsPane.getChildren().add(card);
            }
        }
    }

    @FXML
    private void createNewAccount() {
        if (user == null) return;
        String type = accountTypeCombo.getValue();
        Account created = banking.createAccount(user.getId(), type);
        if (created != null) {
            Notifications.create().title("Account Opened").text(type + " account created successfully").showInformation();
            refresh();
        } else {
            Notifications.create().title("Error").text("Failed to create account (possible duplicate)").showError();
        }
    }
}
