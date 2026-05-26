package com.odap.util;

import com.odap.model.Account;
import com.odap.model.Transaction;
import com.odap.model.User;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.util.List;

public class PDFExporter {
    private static final Logger log = LoggerFactory.getLogger(PDFExporter.class);

    public void export(User user, List<Account> accounts, List<Transaction> txs, String path) {
        if (txs == null) txs = new java.util.ArrayList<>();
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            PDPageContentStream cs = new PDPageContentStream(doc, page);
            PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font normal = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

            cs.setFont(bold, 18);
            cs.beginText();
            cs.newLineAtOffset(50, 780);
            cs.showText("ODAP Bank - Account Statement");
            cs.endText();

            cs.setFont(normal, 12);
            cs.beginText();
            cs.newLineAtOffset(50, 755);
            cs.showText("Customer: " + user.getFullName() + "  " + user.getPayeeAddress());
            cs.newLineAtOffset(0, -18);
            cs.showText("Generated: " + java.time.LocalDateTime.now().toString());
            cs.endText();

            cs.setFont(bold, 11);
            cs.beginText();
            cs.newLineAtOffset(50, 710);
            cs.showText("Accounts");
            cs.endText();

            cs.setFont(normal, 10);
            int y = 690;
            java.math.BigDecimal total = java.math.BigDecimal.ZERO;
            for (Account a : accounts) {
                cs.beginText();
                cs.newLineAtOffset(50, y);
                cs.showText(a.getAccountNumber() + " (" + a.getAccountType() + ")   Balance: " + CurrencyUtil.format(a.getBalance()));
                cs.endText();
                total = total.add(a.getBalance() != null ? a.getBalance() : java.math.BigDecimal.ZERO);
                y -= 16;
            }
            cs.beginText();
            cs.newLineAtOffset(50, y - 10);
            cs.showText("Total Balance: " + CurrencyUtil.format(total));
            cs.endText();

            y -= 40;
            cs.setFont(bold, 11);
            cs.beginText();
            cs.newLineAtOffset(50, y);
            cs.showText("Recent Transactions");
            cs.endText();
            y -= 20;

            cs.setFont(normal, 9);
            for (Transaction t : txs.subList(0, Math.min(25, txs.size()))) {
                if (y < 80) break;
                cs.beginText();
                cs.newLineAtOffset(50, y);
                String line = t.getTimestamp().substring(5, 16) + "  " + t.getTransactionType() + "  " + CurrencyUtil.formatShort(t.getAmount()) + "   " + (t.getDescription() != null ? t.getDescription() : "");
                cs.showText(line.length() > 85 ? line.substring(0, 82) + "..." : line);
                cs.endText();
                y -= 14;
            }

            cs.setFont(normal, 9);
            cs.beginText();
            cs.newLineAtOffset(50, 50);
            cs.showText("ODAP Bank - Confidential - Page 1 of 1");
            cs.endText();
            cs.close();
            doc.save(path);
        } catch (IOException e) { log.error("PDF export failed", e); }
    }
}
