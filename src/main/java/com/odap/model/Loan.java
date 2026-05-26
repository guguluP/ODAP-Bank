package com.odap.model;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import java.math.BigDecimal;
import java.util.Objects;

public class Loan {
    private final SimpleIntegerProperty id = new SimpleIntegerProperty();
    private final SimpleIntegerProperty userId = new SimpleIntegerProperty();
    private final SimpleObjectProperty<BigDecimal> amount = new SimpleObjectProperty<>(BigDecimal.ZERO);
    private final SimpleIntegerProperty termMonths = new SimpleIntegerProperty();
    private final SimpleObjectProperty<BigDecimal> interestRate = new SimpleObjectProperty<>(BigDecimal.ZERO);
    private final SimpleStringProperty status = new SimpleStringProperty();
    private final SimpleStringProperty createdAt = new SimpleStringProperty();
    private final SimpleStringProperty approvedAt = new SimpleStringProperty();

    public Loan() {}

    public Loan(int id, int userId, BigDecimal amount, int termMonths, BigDecimal interestRate, String status, String createdAt, String approvedAt) {
        setId(id);
        setUserId(userId);
        setAmount(amount);
        setTermMonths(termMonths);
        setInterestRate(interestRate);
        setStatus(status);
        setCreatedAt(createdAt);
        setApprovedAt(approvedAt != null ? approvedAt : "");
    }

    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public SimpleIntegerProperty idProperty() { return id; }

    public int getUserId() { return userId.get(); }
    public void setUserId(int userId) { this.userId.set(userId); }
    public SimpleIntegerProperty userIdProperty() { return userId; }

    public BigDecimal getAmount() { return amount.get(); }
    public void setAmount(BigDecimal amount) { this.amount.set(amount != null ? amount : BigDecimal.ZERO); }
    public SimpleObjectProperty<BigDecimal> amountProperty() { return amount; }

    public int getTermMonths() { return termMonths.get(); }
    public void setTermMonths(int termMonths) { this.termMonths.set(termMonths); }
    public SimpleIntegerProperty termMonthsProperty() { return termMonths; }

    public BigDecimal getInterestRate() { return interestRate.get(); }
    public void setInterestRate(BigDecimal interestRate) { this.interestRate.set(interestRate != null ? interestRate : BigDecimal.ZERO); }
    public SimpleObjectProperty<BigDecimal> interestRateProperty() { return interestRate; }

    public String getStatus() { return status.get(); }
    public void setStatus(String status) { this.status.set(status); }
    public SimpleStringProperty statusProperty() { return status; }

    public String getCreatedAt() { return createdAt.get(); }
    public void setCreatedAt(String createdAt) { this.createdAt.set(createdAt); }
    public SimpleStringProperty createdAtProperty() { return createdAt; }

    public String getApprovedAt() { return approvedAt.get(); }
    public void setApprovedAt(String approvedAt) { this.approvedAt.set(approvedAt); }
    public SimpleStringProperty approvedAtProperty() { return approvedAt; }

    @Override
    public String toString() {
        return getAmount() + " " + (getStatus() != null ? getStatus() : "");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Loan loan = (Loan) o;
        return getId() == loan.getId();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
