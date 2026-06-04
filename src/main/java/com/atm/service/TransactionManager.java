package com.atm.service;

import com.atm.model.Account;
import com.atm.model.Transaction;
import com.atm.model.TransactionType;
import com.atm.storage.DataStore;
import com.atm.util.CurrencyUtil;
import com.atm.util.ValidationResult;

import java.util.List;
import java.util.Optional;

/**
 * Core transaction processing: withdraw, deposit, transfer, balance inquiry.
 */
public class TransactionManager {
    public static final double DAILY_WITHDRAWAL_LIMIT = 10000.0;
    public static final double MAX_SINGLE_TRANSACTION = 50000.0;

    private final DataStore dataStore;

    public TransactionManager(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public Optional<Account> getAccount(String userId) {
        return dataStore.findAccountByUserId(userId);
    }

    public Optional<Account> resolveRecipient(String identifier) {
        return dataStore.findRecipientAccount(identifier);
    }

    public ValidationResult withdraw(String userId, double amount) {
        ValidationResult validation = validateAmount(amount);
        if (!validation.isValid()) {
            return validation;
        }

        Optional<Account> accountOpt = getAccount(userId);
        if (accountOpt.isEmpty()) {
            return ValidationResult.error("Account not found.");
        }

        Account account = accountOpt.get();
        account.resetDailyWithdrawalIfNeeded();

        if (amount > MAX_SINGLE_TRANSACTION) {
            return ValidationResult.error("Maximum single withdrawal is " + CurrencyUtil.format(MAX_SINGLE_TRANSACTION) + ".");
        }

        if (account.getDailyWithdrawn() + amount > DAILY_WITHDRAWAL_LIMIT) {
            double remaining = DAILY_WITHDRAWAL_LIMIT - account.getDailyWithdrawn();
            return ValidationResult.error("Daily withdrawal limit exceeded. Remaining today: " + CurrencyUtil.format(remaining) + ".");
        }

        if (account.getBalance() < amount) {
            return ValidationResult.error("Insufficient balance. Available: " + CurrencyUtil.format(account.getBalance()) + ".");
        }

        account.setBalance(account.getBalance() - amount);
        account.setDailyWithdrawn(account.getDailyWithdrawn() + amount);

        Transaction tx = new Transaction(userId, TransactionType.WITHDRAWAL, amount,
                account.getBalance(), "Cash withdrawal");
        account.addTransaction(tx);
        dataStore.save();
        return ValidationResult.ok();
    }

    public Transaction getLastTransaction(String userId) {
        return getAccount(userId)
                .map(a -> a.getTransactions().isEmpty() ? null : a.getTransactions().get(0))
                .orElse(null);
    }

    public ValidationResult deposit(String userId, double amount) {
        ValidationResult validation = validateAmount(amount);
        if (!validation.isValid()) {
            return validation;
        }

        if (amount > MAX_SINGLE_TRANSACTION) {
            return ValidationResult.error("Maximum single deposit is " + CurrencyUtil.format(MAX_SINGLE_TRANSACTION) + ".");
        }

        Optional<Account> accountOpt = getAccount(userId);
        if (accountOpt.isEmpty()) {
            return ValidationResult.error("Account not found.");
        }

        Account account = accountOpt.get();
        account.setBalance(account.getBalance() + amount);

        Transaction tx = new Transaction(userId, TransactionType.DEPOSIT, amount,
                account.getBalance(), "Cash deposit");
        account.addTransaction(tx);
        dataStore.save();
        return ValidationResult.ok();
    }

    /**
     * Transfers funds between accounts. Recipient can be User ID or account number.
     */
    public TransferResult transfer(String fromUserId, String recipientIdentifier, double amount) {
        if (recipientIdentifier == null || recipientIdentifier.isBlank()) {
            return TransferResult.failure("Please enter recipient User ID or account number.");
        }

        ValidationResult validation = validateAmount(amount);
        if (!validation.isValid()) {
            return TransferResult.failure(validation.getMessage());
        }

        Optional<Account> fromOpt = getAccount(fromUserId);
        if (fromOpt.isEmpty()) {
            return TransferResult.failure("Your account was not found.");
        }

        Account fromAccount = fromOpt.get();

        Optional<Account> toOpt = dataStore.findRecipientAccount(recipientIdentifier);
        if (toOpt.isEmpty()) {
            return TransferResult.failure("Recipient not found. Use User ID (e.g. 1002) or account (e.g. ACC-1002).");
        }

        Account toAccount = toOpt.get();

        if (fromAccount.getUserId().equals(toAccount.getUserId())) {
            return TransferResult.failure("Cannot transfer to your own account.");
        }

        if (amount > MAX_SINGLE_TRANSACTION) {
            return TransferResult.failure("Maximum single transfer is " + CurrencyUtil.format(MAX_SINGLE_TRANSACTION) + ".");
        }

        if (fromAccount.getBalance() < amount) {
            return TransferResult.failure("Insufficient balance. Available: "
                    + CurrencyUtil.format(fromAccount.getBalance()) + ".");
        }

        fromAccount.setBalance(fromAccount.getBalance() - amount);
        toAccount.setBalance(toAccount.getBalance() + amount);

        Transaction outTx = new Transaction(fromUserId, TransactionType.TRANSFER_OUT, amount,
                fromAccount.getBalance(),
                "Transfer to " + toAccount.getAccountHolderName() + " (" + toAccount.getAccountNumber() + ")",
                toAccount.getAccountNumber());
        fromAccount.addTransaction(outTx);

        Transaction inTx = new Transaction(toAccount.getUserId(), TransactionType.TRANSFER_IN, amount,
                toAccount.getBalance(),
                "Transfer from " + fromAccount.getAccountHolderName() + " (" + fromAccount.getAccountNumber() + ")",
                fromAccount.getAccountNumber());
        toAccount.addTransaction(inTx);

        dataStore.save();

        return TransferResult.success(outTx, inTx, toAccount, amount);
    }

    public Transaction recordBalanceInquiry(String userId) {
        Optional<Account> accountOpt = getAccount(userId);
        if (accountOpt.isEmpty()) {
            return null;
        }
        Account account = accountOpt.get();
        Transaction tx = new Transaction(userId, TransactionType.BALANCE_INQUIRY, 0,
                account.getBalance(), "Balance inquiry");
        account.addTransaction(tx);
        dataStore.save();
        return tx;
    }

    public List<Transaction> getTransactionHistory(String userId) {
        return getAccount(userId)
                .map(Account::getTransactions)
                .orElse(List.of());
    }

    public double getBalance(String userId) {
        return getAccount(userId).map(Account::getBalance).orElse(0.0);
    }

    private ValidationResult validateAmount(double amount) {
        if (amount <= 0) {
            return ValidationResult.error("Amount must be greater than zero.");
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount)) {
            return ValidationResult.error("Invalid amount.");
        }
        return ValidationResult.ok();
    }
}
