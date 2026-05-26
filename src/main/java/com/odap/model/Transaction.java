package com.odap.model;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import java.math.BigDecimal;
import java.util.Objects;

public class Transaction {
    private final SimpleIntegerProperty id = new SimpleIntegerProperty();
    private final SimpleIntegerProperty accountId = new SimpleIntegerProperty();
    private final SimpleStringProperty transactionType = new SimpleStringProperty();
    private final SimpleObjectProperty<BigDecimal> amount = new SimpleObjectProperty<>(BigDecimal.ZERO);
    private final SimpleStringProperty description = new SimpleStringProperty();
    private final SimpleStringProperty category = new SimpleStringProperty();
    private final SimpleStringProperty timestamp = new SimpleStringProperty();
    private final SimpleObjectProperty<Integer> toAccountId = new SimpleObjectProperty<>();
    private final SimpleStringProperty payeeAddress = new SimpleStringProperty();

    public Transaction() {}

    public Transaction(int id, int accountId, String transactionType, BigDecimal amount, String description, String category, String timestamp, Integer toAccountId, String payeeAddress) {
        setId(id);
        setAccountId(accountId);
        setTransactionType(transactionType);
        setAmount(amount);
        setDescription(description);
        setCategory(category);
        setTimestamp(timestamp);
        setToAccountId(toAccountId);
        setPayeeAddress(payeeAddress != null ? payeeAddress : "");
    }

    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public SimpleIntegerProperty idProperty() { return id; }

    public int getAccountId() { return accountId.get(); }
    public void setAccountId(int accountId) { this.accountId.set(accountId); }
    public SimpleIntegerProperty accountIdProperty() { return accountId; }

    public String getTransactionType() { return transactionType.get(); }
    public void setTransactionType(String transactionType) { this.transactionType.set(transactionType); }
    public SimpleStringProperty transactionTypeProperty() { return transactionType; }

    public BigDecimal getAmount() { return amount.get(); }
    public void setAmount(BigDecimal amount) { this.amount.set(amount != null ? amount : BigDecimal.ZERO); }
    public SimpleObjectProperty<BigDecimal> amountProperty() { return amount; }

    public String getDescription() { return description.get(); }
    public void setDescription(String description) { this.description.set(description); }
    public SimpleStringProperty descriptionProperty() { return description; }

    public String getCategory() { return category.get(); }
    public void setCategory(String category) { this.category.set(category); }
    public SimpleStringProperty categoryProperty() { return category; }

    public String getTimestamp() { return timestamp.get(); }
    public void setTimestamp(String timestamp) { this.timestamp.set(timestamp); }
    public SimpleStringProperty timestampProperty() { return timestamp; }

    public Integer getToAccountId() { return toAccountId.get(); }
    public void setToAccountId(Integer toAccountId) { this.toAccountId.set(toAccountId); }
    public SimpleObjectProperty<Integer> toAccountIdProperty() { return toAccountId; }

    public String getPayeeAddress() { return payeeAddress.get(); }
    public void setPayeeAddress(String payeeAddress) { this.payeeAddress.set(payeeAddress); }
    public SimpleStringProperty payeeAddressProperty() { return payeeAddress; }

    @Override
    public String toString() {
        String ts = getTimestamp() != null ? getTimestamp() : "";
        String type = getTransactionType() != null ? getTransactionType() : "";
        return ts + " " + type + " " + getAmount();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return getId() == that.getId();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
