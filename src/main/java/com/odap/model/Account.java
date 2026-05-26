package com.odap.model;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import java.math.BigDecimal;
import java.util.Objects;

public class Account {
    private final SimpleIntegerProperty id = new SimpleIntegerProperty();
    private final SimpleIntegerProperty userId = new SimpleIntegerProperty();
    private final SimpleStringProperty accountType = new SimpleStringProperty();
    private final SimpleStringProperty accountNumber = new SimpleStringProperty();
    private final SimpleObjectProperty<BigDecimal> balance = new SimpleObjectProperty<>(BigDecimal.ZERO);
    private final SimpleStringProperty createdAt = new SimpleStringProperty();

    public Account() {}

    public Account(int id, int userId, String accountType, String accountNumber, BigDecimal balance, String createdAt) {
        setId(id);
        setUserId(userId);
        setAccountType(accountType);
        setAccountNumber(accountNumber);
        setBalance(balance);
        setCreatedAt(createdAt);
    }

    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public SimpleIntegerProperty idProperty() { return id; }

    public int getUserId() { return userId.get(); }
    public void setUserId(int userId) { this.userId.set(userId); }
    public SimpleIntegerProperty userIdProperty() { return userId; }

    public String getAccountType() { return accountType.get(); }
    public void setAccountType(String accountType) { this.accountType.set(accountType); }
    public SimpleStringProperty accountTypeProperty() { return accountType; }

    public String getAccountNumber() { return accountNumber.get(); }
    public void setAccountNumber(String accountNumber) { this.accountNumber.set(accountNumber); }
    public SimpleStringProperty accountNumberProperty() { return accountNumber; }

    public BigDecimal getBalance() { return balance.get(); }
    public void setBalance(BigDecimal balance) { this.balance.set(balance != null ? balance : BigDecimal.ZERO); }
    public SimpleObjectProperty<BigDecimal> balanceProperty() { return balance; }

    public String getCreatedAt() { return createdAt.get(); }
    public void setCreatedAt(String createdAt) { this.createdAt.set(createdAt); }
    public SimpleStringProperty createdAtProperty() { return createdAt; }

    @Override
    public String toString() {
        String type = getAccountType() != null ? getAccountType() : "";
        String num = getAccountNumber() != null ? getAccountNumber() : "";
        return type + " " + num;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Account account = (Account) o;
        return getId() == account.getId();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
