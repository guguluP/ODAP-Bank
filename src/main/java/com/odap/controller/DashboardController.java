package com.odap.controller;

import com.odap.model.Account;
import com.odap.model.Transaction;
import com.odap.model.User;
import com.odap.service.BankingService;
import com.odap.util.AnimationUtils;
import com.odap.util.CurrencyUtil;
import com.odap.util.ThemeManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class DashboardController {
    @FXML private Label greetingLabel;
    @FXML private Label totalBalanceLabel;
    @FXML private Label checkingBalance;
    @FXML private Label savingsBalance;
    @FXML private Label monthSpent;
    @FXML private Label recentCount;
    @FXML private PieChart spendingPie;
    @FXML private LineChart<Number, Number> balanceLine;
    @FXML private ListView<String> recentList;
    @FXML private HBox metricsBox;

    private User user;
    private final BankingService banking = new BankingService();

    public void setUser(User u) {
        this.user = u;
        refresh();
    }

    @FXML
    public void initialize() {
        if (metricsBox.getScene() != null) {
            ThemeManager.getInstance().loadAdditionalStylesheet(metricsBox.getScene(), "/css/dashboard.css");
        }
    }

    private String formatTxTimestamp(String ts) {
        if (ts == null || ts.length() < 16) return "  ";
        return ts.substring(5, 16) + "  ";
    }

    public void refresh() {
        if (user == null) return;
        greetingLabel.setText("Good day, " + user.getFullName().split(" ")[0]);
        List<Account> accs = banking.getAccountsForUser(user.getId());
        BigDecimal total = banking.getTotalBalance(user.getId());

        BigDecimal chk = BigDecimal.ZERO, sav = BigDecimal.ZERO;
        for (Account a : accs) {
            if ("CHECKING".equals(a.getAccountType())) chk = a.getBalance();
            else sav = a.getBalance();
        }

        Map<String, BigDecimal> spend = banking.getSpendingByCategory(user.getId());
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        spend.forEach((k, v) -> pieData.add(new PieChart.Data(k, v.doubleValue())));
        spendingPie.setData(pieData);

        // Simple line data (current + 5 dummy decreasing)
        balanceLine.getData().clear();
        javafx.scene.chart.XYChart.Series<Number, Number> series = new javafx.scene.chart.XYChart.Series<>();
        series.setName("Balance");
        double base = total.doubleValue();
        for (int i = 5; i >= 0; i--) {
            series.getData().add(new javafx.scene.chart.XYChart.Data<>(i, base * (0.92 + (i * 0.015))));
        }
        balanceLine.getData().add(series);

        List<Transaction> recent = banking.getRecentTransactions(accs.isEmpty() ? 0 : accs.get(0).getId(), 6);
        ObservableList<String> items = FXCollections.observableArrayList();
        for (Transaction t : recent) {
            items.add(formatTxTimestamp(t.getTimestamp()) + t.getTransactionType() + "  " + CurrencyUtil.formatShort(t.getAmount()) + "  " + (t.getDescription() != null ? t.getDescription() : ""));
        }
        recentList.setItems(items);

        BigDecimal spent = spend.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);

        // === MAGIC: Animated counters + staggered entrance ===
        totalBalanceLabel.setText(CurrencyUtil.format(0));
        checkingBalance.setText(CurrencyUtil.format(0));
        savingsBalance.setText(CurrencyUtil.format(0));
        monthSpent.setText(CurrencyUtil.format(0));
        recentCount.setText("0");

        AnimationUtils.animateMoneyCounter(totalBalanceLabel, 0, total.doubleValue(), 920);
        AnimationUtils.animateMoneyCounter(checkingBalance, 0, chk.doubleValue(), 780);
        AnimationUtils.animateMoneyCounter(savingsBalance, 0, sav.doubleValue(), 840);
        AnimationUtils.animateMoneyCounter(monthSpent, 0, spent.doubleValue(), 760);
        recentCount.setText(String.valueOf(recent.size()));

        AnimationUtils.fadeInStaggered(metricsBox, 70);
    }

    @FXML private void quickTransfer() { if (MainShellController.instance != null) MainShellController.instance.loadView("TransferView.fxml", null); }
    @FXML private void quickBillPay() { if (MainShellController.instance != null) MainShellController.instance.loadView("BillPayView.fxml", null); }
    @FXML private void quickLoan() { if (MainShellController.instance != null) MainShellController.instance.loadView("LoansView.fxml", null); }
}
