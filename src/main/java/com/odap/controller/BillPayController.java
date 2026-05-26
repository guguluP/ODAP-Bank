package com.odap.controller;

import com.odap.model.Account;
import com.odap.model.User;
import com.odap.service.BankingService;
import com.odap.util.AnimationUtils;
import com.odap.util.CurrencyUtil;
import com.odap.util.ThemeManager;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import org.controlsfx.control.Notifications;
import java.util.List;

public class BillPayController {
    @FXML private FlowPane billerPane;
    @FXML private ComboBox<Account> accountCombo;
    @FXML private TextField amountField;
    @FXML private Label resultLabel;
    private User user;
    private final BankingService banking = new BankingService();
    private String selectedBiller = "Electric";

    private final java.util.Map<String, String> billerToCategory = java.util.Map.of(
        "Electric", "Utilities",
        "Rent", "Rent",
        "Internet", "Utilities",
        "Netflix", "Entertainment",
        "Insurance", "Insurance"
    );
    private final String[] billers = billerToCategory.keySet().toArray(new String[0]);

    public void setUser(User u) { this.user = u; refresh(); }

    @FXML public void initialize() {
        if (billerPane.getScene() != null) {
            ThemeManager.getInstance().loadAdditionalStylesheet(billerPane.getScene(), "/css/billpay.css");
        }
        for (String b : billers) {
            VBox card = new VBox(4);
            card.getStyleClass().add("biller-card");
            card.setPrefWidth(110);
            card.setPrefHeight(70);
            card.setAlignment(Pos.CENTER);
            
            card.setOnMouseEntered(e -> card.setScaleX(1.05));
            card.setOnMouseExited(e -> card.setScaleX(1.0));
            
            card.setOnMouseClicked(e -> {
                selectedBiller = b;
                AnimationUtils.pulseSuccess(card);
                resultLabel.setText("Selected: " + b);
            });
            Label l = new Label(b);
            l.setStyle("-fx-font-weight:600;");
            card.getChildren().add(l);
            billerPane.getChildren().add(card);
        }
    }

    public void refresh() {
        if (user == null) return;
        List<Account> accs = banking.getAccountsForUser(user.getId());
        accountCombo.getItems().setAll(accs);
        if (!accs.isEmpty()) accountCombo.getSelectionModel().select(0);
        java.util.function.UnaryOperator<javafx.scene.control.TextFormatter.Change> f = ch -> ch.getControlNewText().matches("\\d*(\\.\\d{0,2})?") ? ch : null;
        amountField.setTextFormatter(new javafx.scene.control.TextFormatter<>(f));
    }

    @FXML
    private void payBill() {
        Account acc = accountCombo.getValue();
        java.math.BigDecimal amt;
        try { amt = new java.math.BigDecimal(amountField.getText()); } catch (Exception e) { resultLabel.setText("Bad amount"); return; }
        if (acc == null) return;
        String category = billerToCategory.getOrDefault(selectedBiller, "Utilities");
        boolean ok = banking.billPay(acc.getId(), selectedBiller, amt, category);
        if (ok) {
            Notifications.create().title("Paid").text(selectedBiller + " " + CurrencyUtil.format(amt)).showInformation();
            amountField.clear();
            resultLabel.setText("Payment successful");
        } else {
            Notifications.create().title("Failed").text("Insufficient balance").showError();
        }
    }
}
