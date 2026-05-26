package com.odap.controller;

import com.odap.model.Loan;
import com.odap.model.User;
import com.odap.service.LoanService;
import com.odap.util.CurrencyUtil;
import com.odap.util.ThemeManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.controlsfx.control.Notifications;
import java.math.BigDecimal;
import java.util.List;

public class LoansController {
    @FXML private Slider amountSlider;
    @FXML private Slider termSlider;
    @FXML private Label calcLabel;
    @FXML private Label statusLabel;
    @FXML private ListView<String> loanList;

    private User user;
    private final LoanService loanService = new LoanService();
    private static final double DEFAULT_LOAN_RATE = 6.5;

    public void setUser(User u) { this.user = u; refresh(); }

    @FXML public void initialize() {
        if (loanList.getScene() != null) {
            ThemeManager.getInstance().loadAdditionalStylesheet(loanList.getScene(), "/css/loans.css");
        }
        amountSlider.valueProperty().addListener((o,ov,n) -> updateCalc());
        termSlider.valueProperty().addListener((o,ov,n) -> updateCalc());
        updateCalc();
    }

    private void updateCalc() {
        BigDecimal p = BigDecimal.valueOf(amountSlider.getValue());
        int m = (int) termSlider.getValue();
        BigDecimal pay = loanService.calculateMonthlyPayment(p, m, BigDecimal.valueOf(DEFAULT_LOAN_RATE));
        calcLabel.setText(CurrencyUtil.format(p) + " over " + m + " mo  ~ " + CurrencyUtil.format(pay) + "/mo @ 6.5%");
    }

    public void refresh() {
        if (user == null) return;
        List<Loan> loans = loanService.getUserLoans(user.getId());
        loanList.getItems().clear();
        for (Loan l : loans) {
            loanList.getItems().add(l.getAmount() + " " + l.getStatus() + " " + l.getTermMonths() + "mo");
        }
    }

    @FXML
    private void submitLoan() {
        BigDecimal amt = BigDecimal.valueOf(amountSlider.getValue());
        int term = (int) termSlider.getValue();
        loanService.apply(user.getId(), amt, term, BigDecimal.valueOf(DEFAULT_LOAN_RATE));
        Notifications.create().title("Application Submitted").text("Loan request created").showInformation();
        statusLabel.setText("Pending review");
        refresh();
    }
}
