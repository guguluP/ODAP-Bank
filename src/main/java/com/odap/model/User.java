package com.odap.model;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import java.util.Objects;

public class User {
    private final SimpleIntegerProperty id = new SimpleIntegerProperty();
    private final SimpleStringProperty username = new SimpleStringProperty();
    private final SimpleStringProperty passwordHash = new SimpleStringProperty();
    private final SimpleStringProperty fullName = new SimpleStringProperty();
    private final SimpleStringProperty email = new SimpleStringProperty();
    private final SimpleStringProperty role = new SimpleStringProperty();
    private final SimpleStringProperty payeeAddress = new SimpleStringProperty();
    private final SimpleStringProperty createdAt = new SimpleStringProperty();

    public User() {}

    public User(int id, String username, String passwordHash, String fullName, String email, String role, String payeeAddress, String createdAt) {
        setId(id);
        setUsername(username);
        setPasswordHash(passwordHash);
        setFullName(fullName);
        setEmail(email);
        setRole(role);
        setPayeeAddress(payeeAddress);
        setCreatedAt(createdAt);
    }

    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public SimpleIntegerProperty idProperty() { return id; }

    public String getUsername() { return username.get(); }
    public void setUsername(String username) { this.username.set(username); }
    public SimpleStringProperty usernameProperty() { return username; }

    public String getPasswordHash() { return passwordHash.get(); }
    public void setPasswordHash(String passwordHash) { this.passwordHash.set(passwordHash); }
    public SimpleStringProperty passwordHashProperty() { return passwordHash; }

    public String getFullName() { return fullName.get(); }
    public void setFullName(String fullName) { this.fullName.set(fullName); }
    public SimpleStringProperty fullNameProperty() { return fullName; }

    public String getEmail() { return email.get(); }
    public void setEmail(String email) { this.email.set(email); }
    public SimpleStringProperty emailProperty() { return email; }

    public String getRole() { return role.get(); }
    public void setRole(String role) { this.role.set(role); }
    public SimpleStringProperty roleProperty() { return role; }

    public String getPayeeAddress() { return payeeAddress.get(); }
    public void setPayeeAddress(String payeeAddress) { this.payeeAddress.set(payeeAddress); }
    public SimpleStringProperty payeeAddressProperty() { return payeeAddress; }

    public String getCreatedAt() { return createdAt.get(); }
    public void setCreatedAt(String createdAt) { this.createdAt.set(createdAt); }
    public SimpleStringProperty createdAtProperty() { return createdAt; }

    @Override
    public String toString() {
        return getUsername() != null ? getUsername() : "";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return getId() == user.getId();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
