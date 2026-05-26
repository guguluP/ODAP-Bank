package com.odap.util;

import com.odap.dao.*;
import com.odap.service.*;

public final class ServiceFactory {
    private ServiceFactory() {}

    private static final AuthService AUTH_SERVICE = new AuthService();
    private static final BankingService BANKING_SERVICE = new BankingService();
    private static final LoanService LOAN_SERVICE = new LoanService();

    public static AuthService getAuthService() { return AUTH_SERVICE; }
    public static BankingService getBankingService() { return BANKING_SERVICE; }
    public static LoanService getLoanService() { return LOAN_SERVICE; }

    private static final AccountDAO ACCOUNT_DAO = new AccountDAO();
    private static final TransactionDAO TRANSACTION_DAO = new TransactionDAO();
    private static final UserDAO USER_DAO = new UserDAO();
    private static final LoanDAO LOAN_DAO = new LoanDAO();

    public static AccountDAO getAccountDAO() { return ACCOUNT_DAO; }
    public static TransactionDAO getTransactionDAO() { return TRANSACTION_DAO; }
    public static UserDAO getUserDAO() { return USER_DAO; }
    public static LoanDAO getLoanDAO() { return LOAN_DAO; }
}