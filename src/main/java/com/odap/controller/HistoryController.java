package com.odap.controller;

import com.odap.model.Account;
import com.odap.model.Transaction;
import com.odap.model.User;
import com.odap.service.BankingService;
import com.odap.service.ReportService;
import com.odap.util.CurrencyUtil;
import com.odap.util.ThemeManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class HistoryController {
    @FXML private TableView<Transaction> txTable;
    @FXML private TableColumn<Transaction, String> colDate;
    @FXML private TableColumn<Transaction, String> colType;
    @FXML private TableColumn<Transaction, String> colAmount;
    @FXML private TableColumn<Transaction, String> colDesc;
    @FXML private TableColumn<Transaction, String> colCat;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> typeFilter;
    @FXML private DatePicker fromDate;
    @FXML private DatePicker toDate;

    private User user;
    private final BankingService banking = new BankingService();
    private final ReportService report = new ReportService();
    private ObservableList<Transaction> master = FXCollections.observableArrayList();
    private FilteredList<Transaction> filtered;

    public void setUser(User u) { this.user = u; refresh(); }

    private String formatTimestamp(String ts) {
        if (ts == null || ts.length() < 16) return "";
        return ts.substring(0, 16).replace('T', ' ');
    }

    @FXML public void initialize() {
        if (txTable.getScene() != null) {
            ThemeManager.getInstance().loadAdditionalStylesheet(txTable.getScene(), "/css/history.css");
        }
        typeFilter.getItems().addAll("ALL", "DEPOSIT", "WITHDRAW", "TRANSFER", "BILLPAY", "LOAN");
        typeFilter.getSelectionModel().select("ALL");

        colDate.setCellValueFactory(c -> new SimpleStringProperty(formatTimestamp(c.getValue().getTimestamp())));
        colType.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTransactionType()));
        colAmount.setCellValueFactory(c -> new SimpleStringProperty(CurrencyUtil.format(c.getValue().getAmount())));
        colDesc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescription() != null ? c.getValue().getDescription() : ""));
        colCat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory() != null ? c.getValue().getCategory() : ""));

        filtered = new FilteredList<>(master, p -> true);
        txTable.setItems(filtered);
        txTable.setFixedCellSize(48);
        txTable.setCache(true);
        searchField.textProperty().addListener((o,ov,nv) -> applyFilters());
    }

    public void refresh() {
        if (user == null) return;
        master.clear();
        List<Account> accs = banking.getAccountsForUser(user.getId());
        for (Account a : accs) {
            master.addAll(banking.getRecentTransactions(a.getId(), 200));
        }
        applyFilters();
    }

    private LocalDate safeParseDate(String ts) {
        if (ts == null || ts.length() < 10) return null;
        try {
            return LocalDate.parse(ts.substring(0, 10));
        } catch (Exception e) {
            return null;
        }
    }

    @FXML
    public void applyFilters() {
        String search = searchField.getText() == null ? "" : searchField.getText().toLowerCase();
        String type = typeFilter.getValue();
        LocalDate from = fromDate.getValue();
        LocalDate to = toDate.getValue();
        filtered.setPredicate(t -> {
            boolean match = true;
            if (!search.isEmpty()) match &= (t.getDescription() != null && t.getDescription().toLowerCase().contains(search)) || (t.getCategory() != null && t.getCategory().toLowerCase().contains(search));
            if (!"ALL".equals(type)) match &= t.getTransactionType().equals(type);
            if (from != null) {
                LocalDate txDate = safeParseDate(t.getTimestamp());
                if (txDate != null) match &= txDate.isAfter(from.minusDays(1));
            }
            if (to != null) {
                LocalDate txDate = safeParseDate(t.getTimestamp());
                if (txDate != null) match &= txDate.isBefore(to.plusDays(1));
            }
            return match;
        });
    }

    @FXML
    private void exportCSV() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Export CSV");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File f = fc.showSaveDialog(txTable.getScene().getWindow());
        if (f != null) {
            List<Account> accs = banking.getAccountsForUser(user.getId());
            report.exportHistoryToCSV(user, accs, filtered.stream().collect(Collectors.toList()), f.getAbsolutePath());
            org.controlsfx.control.Notifications.create().title("Exported").text("CSV saved").showInformation();
        }
    }

    @FXML
    private void exportPDF() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Export PDF Statement");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));
        File f = fc.showSaveDialog(txTable.getScene().getWindow());
        if (f != null) {
            List<Account> accs = banking.getAccountsForUser(user.getId());
            report.exportStatementToPDF(user, accs, filtered.stream().collect(Collectors.toList()), f.getAbsolutePath());
            org.controlsfx.control.Notifications.create().title("Exported").text("PDF statement saved").showInformation();
        }
    }
}
