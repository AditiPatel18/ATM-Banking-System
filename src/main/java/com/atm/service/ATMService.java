package com.atm.service;

import com.atm.model.Account;
import com.atm.model.Transaction;
import com.atm.model.User;
import com.atm.storage.DataStore;
import com.atm.util.SessionManager;

import java.util.List;
import java.util.Optional;

/**
 * Facade coordinating authentication and banking operations for the ATM.
 */
public class ATMService {
    private final DataStore dataStore;
    private final AuthService authService;
    private final TransactionManager transactionManager;

    public ATMService() {
        this.dataStore = new DataStore();
        SessionManager sessionManager = new SessionManager();
        this.authService = new AuthService(dataStore, sessionManager);
        this.transactionManager = new TransactionManager(dataStore);
    }

    public AuthService getAuthService() {
        return authService;
    }

    public TransactionManager getTransactionManager() {
        return transactionManager;
    }

    public DataStore getDataStore() {
        return dataStore;
    }

    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(authService.getSessionManager().getCurrentUser());
    }

    public Optional<Account> getCurrentAccount() {
        return getCurrentUser()
                .flatMap(u -> dataStore.findAccountByUserId(u.getUserId()));
    }

    public List<Transaction> getCurrentUserTransactions() {
        return getCurrentUser()
                .map(u -> transactionManager.getTransactionHistory(u.getUserId()))
                .orElse(List.of());
    }

    public Transaction getLastTransaction() {
        return getCurrentUser()
                .map(u -> transactionManager.getLastTransaction(u.getUserId()))
                .orElse(null);
    }

    public TransferResult transfer(String recipientIdentifier, double amount) {
        return getCurrentUser()
                .map(u -> transactionManager.transfer(u.getUserId(), recipientIdentifier, amount))
                .orElse(TransferResult.failure("Not logged in."));
    }

    /** Reloads current account balance from in-memory store (after transactions). */
    public void refreshSession() {
        getAuthService().requireActiveSession();
    }

    public double getCurrentBalance() {
        return getCurrentUser()
                .map(u -> transactionManager.getBalance(u.getUserId()))
                .orElse(0.0);
    }
}
