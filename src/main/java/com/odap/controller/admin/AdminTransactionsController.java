package com.odap.controller.admin;

import com.odap.model.Transaction;
import com.odap.model.User;
import com.odap.service.BankingService;
import com.odap.util.CurrencyUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class AdminTransactionsController {
    @FXML private TableView<Transaction> txTable;

    private final BankingService banking = new BankingService();

    private String formatTimestamp(String ts) {
        if (ts == null || ts.length() < 16) return "";
        return ts.substring(0, 16).replace('T', ' ');
    }

    @FXML public void initialize() {
        TableColumn<Transaction, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(formatTimestamp(c.getValue().getTimestamp())));
        TableColumn<Transaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTransactionType()));
        TableColumn<Transaction, String> amtCol = new TableColumn<>("Amount");
        amtCol.setCellValueFactory(c -> new SimpleStringProperty(CurrencyUtil.format(c.getValue().getAmount())));
        txTable.getColumns().addAll(dateCol, typeCol, amtCol);
        txTable.setFixedCellSize(48);
        txTable.setCache(true);
        refresh();
    }

    public void setUser(User u) { refresh(); }

    public void refresh() {
        txTable.setItems(FXCollections.observableArrayList(banking.getAllTransactions()));
    }
}
