package com.odap.util;

import com.odap.model.Account;
import com.odap.model.Transaction;
import com.odap.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CSVExporter {
    private static final Logger log = LoggerFactory.getLogger(CSVExporter.class);

    public void export(User user, List<Account> accounts, List<Transaction> txs, String path) {
        try (FileWriter w = new FileWriter(path)) {
            w.write("ODAP Bank Statement for " + user.getFullName() + " (" + user.getPayeeAddress() + ")\n");
            w.write("Generated," + java.time.LocalDateTime.now() + "\n\n");
            w.write("Account,Type,Balance\n");
            for (Account a : accounts) {
                w.write(a.getAccountNumber() + "," + a.getAccountType() + "," + a.getBalance() + "\n");
            }
            w.write("\nDate,Type,Amount,Description,Category\n");
            for (Transaction t : txs) {
                w.write(t.getTimestamp() + "," + t.getTransactionType() + "," + t.getAmount() + ",\"" + (t.getDescription() != null ? t.getDescription().replace("\"", "") : "") + "\"," + (t.getCategory() != null ? t.getCategory() : "") + "\n");
            }
        } catch (IOException e) { log.error("CSV export failed", e); }
    }
}
