package com.odap.service;

import com.odap.dao.LoanDAO;
import com.odap.model.Loan;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class LoanService {
    private final LoanDAO loanDAO = new LoanDAO();
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public BigDecimal calculateMonthlyPayment(BigDecimal principal, int months, BigDecimal annualRate) {
        if (principal == null || annualRate == null) return BigDecimal.ZERO;
        BigDecimal r = annualRate.divide(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(12), 10, java.math.RoundingMode.HALF_UP);
        if (r.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(months), 2, java.math.RoundingMode.HALF_UP);
        }
        // Standard amortization formula
        BigDecimal onePlusR = BigDecimal.ONE.add(r);
        BigDecimal pow = onePlusR.pow(months);
        BigDecimal numerator = principal.multiply(r).multiply(pow);
        BigDecimal denominator = pow.subtract(BigDecimal.ONE);
        return numerator.divide(denominator, 2, java.math.RoundingMode.HALF_UP);
    }

    public Loan apply(int userId, BigDecimal amount, int termMonths, BigDecimal rate) {
        Loan l = new Loan(0, userId, amount, termMonths, rate, "PENDING", LocalDateTime.now().format(TS), null);
        return loanDAO.create(l).orElse(null);
    }

    public List<Loan> getUserLoans(int userId) {
        return loanDAO.findByUserId(userId);
    }

    public List<Loan> getPending() {
        return loanDAO.findByStatus("PENDING");
    }

    public boolean approve(int loanId, int creditToAccountId) {
        return new BankingService().approveLoan(loanId, creditToAccountId);
    }

    public boolean deny(int loanId) {
        return new BankingService().denyLoan(loanId);
    }
}
