package com.odap.controller.admin;

import com.odap.model.Account;
import com.odap.model.User;
import com.odap.service.AuthService;
import com.odap.service.BankingService;
import com.odap.util.CurrencyUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.controlsfx.control.Notifications;

public class AdminCustomersController {
    @FXML private TableView<User> userTable;
    @FXML private TableView<Account> accountTable;
    @FXML private ComboBox<String> newAccountType;
    @FXML private TextField newName;
    @FXML private TextField newEmail;

    private final BankingService banking = new BankingService();
    private final AuthService auth = new AuthService();
    private User selectedUser;

    @SuppressWarnings("unchecked")
    @FXML public void initialize() {
        TableColumn<User, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        TableColumn<User, String> payeeCol = new TableColumn<>("Payee");
        payeeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPayeeAddress()));
        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole()));
        userTable.getColumns().addAll(nameCol, payeeCol, roleCol);

        // Accounts table for selected user (admin monitoring)
        TableColumn<Account, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAccountType()));
        TableColumn<Account, String> numCol = new TableColumn<>("Account Number");
        numCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAccountNumber()));
        TableColumn<Account, String> balCol = new TableColumn<>("Balance");
        balCol.setCellValueFactory(c -> new SimpleStringProperty(CurrencyUtil.format(c.getValue().getBalance())));
        accountTable.getColumns().addAll(typeCol, numCol, balCol);

        newAccountType.getItems().addAll("CHECKING", "SAVINGS");
        newAccountType.getSelectionModel().selectFirst();

        userTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            selectedUser = selected;
            loadUserAccounts();
        });

        refresh();
    }

    public void setUser(User u) { refresh(); }

    public void refresh() {
        userTable.setItems(FXCollections.observableArrayList(banking.getAllUsers()));
        accountTable.setItems(FXCollections.emptyObservableList());
    }

    private void loadUserAccounts() {
        if (selectedUser == null) {
            accountTable.setItems(FXCollections.emptyObservableList());
            return;
        }
        accountTable.setItems(FXCollections.observableArrayList(banking.getAccountsForUser(selectedUser.getId())));
    }

    @FXML private void createAccountForUser() {
        if (selectedUser == null) {
            Notifications.create().title("Error").text("Select a user first").showError();
            return;
        }
        String type = newAccountType.getValue();
        Account created = banking.createAccount(selectedUser.getId(), type);
        if (created != null) {
            Notifications.create().title("Success").text(type + " account created for " + selectedUser.getFullName()).showInformation();
            loadUserAccounts();
        } else {
            Notifications.create().title("Error").text("Failed to create account (possible duplicate number)").showError();
        }
    }

    @FXML private void createCustomer() {
        String name = newName.getText();
        if (name.isEmpty()) return;
        // NOTE: Demo only - new admin-created customers get a default password.
        // In production this should email a secure reset link instead.
        auth.register(name, newEmail.getText(), "pass123");
        Notifications.create().title("Created").text("New customer created with default accounts").showInformation();
        newName.clear();
        newEmail.clear();
        refresh();
        // If a user was selected, refresh their accounts panel too
        loadUserAccounts();
    }
}
