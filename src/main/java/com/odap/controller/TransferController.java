package com.odap.controller;

import com.odap.model.Account;
import com.odap.model.User;
import com.odap.service.BankingService;
import com.odap.util.AnimationUtils;
import com.odap.util.CurrencyUtil;
import com.odap.util.ThemeManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import org.controlsfx.control.Notifications;
import java.util.List;

public class TransferController {
    @FXML private ComboBox<Account> fromCombo;
    @FXML private TextField toField;
    @FXML private TextField amountField;
    @FXML private TextField descField;
    @FXML private Button sendBtn;
    @FXML private Label statusLabel;

    private User user;
    private final BankingService banking = new BankingService();

    public void setUser(User u) { this.user = u; refresh(); }

    @FXML public void initialize() {
        if (fromCombo.getScene() != null) {
            ThemeManager.getInstance().loadAdditionalStylesheet(fromCombo.getScene(), "/css/transfer.css");
        }
        fromCombo.setConverter(new StringConverter<>() {
            public String toString(Account a) { return a == null ? "" : a.getAccountType() + " " + a.getAccountNumber(); }
            public Account fromString(String s) { return null; }
        });
        java.util.function.UnaryOperator<javafx.scene.control.TextFormatter.Change> f = ch -> ch.getControlNewText().matches("\\d*(\\.\\d{0,2})?") ? ch : null;
        amountField.setTextFormatter(new javafx.scene.control.TextFormatter<>(f));
    }

    public void refresh() {
        if (user == null) return;
        List<Account> accs = banking.getAccountsForUser(user.getId());
        fromCombo.getItems().setAll(accs);
        if (!accs.isEmpty()) fromCombo.getSelectionModel().select(0);
        statusLabel.setText("");
    }

    @FXML
    private void performTransfer() {
        Account from = fromCombo.getValue();
        String to = toField.getText().trim();
        java.math.BigDecimal amt;
        try { amt = new java.math.BigDecimal(amountField.getText().trim()); } catch (Exception e) { statusLabel.setText("Invalid amount"); return; }
        String desc = descField.getText().trim();
        if (from == null || to.isEmpty() || amt.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            statusLabel.setText("Please complete all fields");
            return;
        }

        // RBI Demo: High-value transaction notice (> ₹10 Lakh)
        if (amt.compareTo(new java.math.BigDecimal("1000000")) > 0) {
            statusLabel.setText("High-value transfer (> ₹10 Lakh) — RBI reporting may apply (Demo)");
        }

        boolean ok = banking.transfer(from.getId(), to, amt, desc.isEmpty() ? "Transfer" : desc);
        if (ok) {
            Notifications.create().title("Success").text("Transferred " + CurrencyUtil.format(amt)).showInformation();
            refresh();
            toField.clear();
            amountField.clear();
            descField.clear();
            statusLabel.setText("Transfer completed");
            AnimationUtils.pulseSuccess(statusLabel);
        } else {
            Notifications.create().title("Failed").text("Insufficient funds or invalid payee").showError();
        }
    }
}
