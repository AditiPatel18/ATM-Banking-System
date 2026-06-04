package com.atm.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Bank account linked to a user with balance and transaction history.
 */
public class Account {
    private String accountNumber;
    private String userId;
    private String accountHolderName;
    private double balance;
    private List<Transaction> transactions;
    private double dailyWithdrawn;
    private LocalDate lastWithdrawalDate;

    public Account() {
        this.transactions = new ArrayList<>();
        this.lastWithdrawalDate = LocalDate.now();
        this.dailyWithdrawn = 0.0;
    }

    public Account(String accountNumber, String userId, String accountHolderName, double balance) {
        this();
        this.accountNumber = accountNumber;
        this.userId = userId;
        this.accountHolderName = accountHolderName;
        this.balance = balance;
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(0, transaction);
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions != null ? transactions : new ArrayList<>();
    }

    public void resetDailyWithdrawalIfNeeded() {
        LocalDate today = LocalDate.now();
        if (lastWithdrawalDate == null || !lastWithdrawalDate.equals(today)) {
            dailyWithdrawn = 0.0;
            lastWithdrawalDate = today;
        }
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public void setAccountHolderName(String accountHolderName) {
        this.accountHolderName = accountHolderName;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public double getDailyWithdrawn() {
        return dailyWithdrawn;
    }

    public void setDailyWithdrawn(double dailyWithdrawn) {
        this.dailyWithdrawn = dailyWithdrawn;
    }

    public LocalDate getLastWithdrawalDate() {
        return lastWithdrawalDate;
    }

    public void setLastWithdrawalDate(LocalDate lastWithdrawalDate) {
        this.lastWithdrawalDate = lastWithdrawalDate;
    }
}
