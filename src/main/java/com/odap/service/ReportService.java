package com.odap.service;

import com.odap.dao.AccountDAO;
import com.odap.dao.TransactionDAO;
import com.odap.model.Account;
import com.odap.model.Transaction;
import com.odap.model.User;
import com.odap.util.CSVExporter;
import com.odap.util.PDFExporter;
import java.util.List;

public class ReportService {
    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO txDAO = new TransactionDAO();

    public void exportHistoryToCSV(User user, List<Account> accounts, List<Transaction> txs, String filePath) {
        new CSVExporter().export(user, accounts, txs, filePath);
    }

    public void exportStatementToPDF(User user, List<Account> accounts, List<Transaction> txs, String filePath) {
        new PDFExporter().export(user, accounts, txs, filePath);
    }

    public List<Transaction> getTransactionsForUser(User u) {
        List<Account> accs = accountDAO.findByUserId(u.getId());
        List<Transaction> all = new java.util.ArrayList<>();
        for (Account a : accs) all.addAll(txDAO.findByAccountId(a.getId()));
        all.sort((t1, t2) -> t2.getTimestamp().compareTo(t1.getTimestamp()));
        return all;
    }
}
