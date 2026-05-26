package com.odap.controller.admin;

import com.odap.model.Account;
import com.odap.model.Loan;
import com.odap.model.User;
import com.odap.service.BankingService;
import com.odap.service.LoanService;
import com.odap.util.CurrencyUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.controlsfx.control.Notifications;
import java.util.List;

public class AdminLoansController {
    @FXML private TableView<Loan> loanTable;

    private final LoanService loanService = new LoanService();
    private final BankingService banking = new BankingService();

    @FXML public void initialize() {
        TableColumn<Loan, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        TableColumn<Loan, String> amtCol = new TableColumn<>("Amount");
        amtCol.setCellValueFactory(c -> new SimpleStringProperty(CurrencyUtil.format(c.getValue().getAmount())));
        TableColumn<Loan, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        loanTable.getColumns().addAll(idCol, amtCol, statusCol);
        refresh();
    }

    public void setUser(User u) { refresh(); }

    public void refresh() {
        loanTable.setItems(FXCollections.observableArrayList(loanService.getPending()));
    }

    @FXML private void approve() {
        Loan l = loanTable.getSelectionModel().getSelectedItem();
        if (l == null) return;
        List<Account> accs = banking.getAccountsForUser(l.getUserId());
        if (accs.isEmpty()) {
            Notifications.create().title("Error").text("Cannot approve: user has no accounts").showError();
            return;
        }
        int creditId = accs.get(0).getId();
        boolean ok = loanService.approve(l.getId(), creditId);
        if (ok) {
            Notifications.create().title("Approved").text("Loan credited").showInformation();
            refresh();
        } else {
            Notifications.create().title("Failed").text("Could not approve loan").showError();
        }
    }

    @FXML private void deny() {
        Loan l = loanTable.getSelectionModel().getSelectedItem();
        if (l == null) return;
        loanService.deny(l.getId());
        refresh();
    }
}
