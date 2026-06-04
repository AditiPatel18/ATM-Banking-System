package com.atm.service;

import com.atm.model.Account;
import com.atm.model.Transaction;

/**
 * Result of a fund transfer operation including both parties' details.
 */
public class TransferResult {
    private final boolean success;
    private final String message;
    private final Transaction senderTransaction;
    private final Transaction recipientTransaction;
    private final Account recipientAccount;
    private final double amount;

    private TransferResult(boolean success, String message, Transaction senderTransaction,
                           Transaction recipientTransaction, Account recipientAccount, double amount) {
        this.success = success;
        this.message = message;
        this.senderTransaction = senderTransaction;
        this.recipientTransaction = recipientTransaction;
        this.recipientAccount = recipientAccount;
        this.amount = amount;
    }

    public static TransferResult success(Transaction senderTx, Transaction recipientTx,
                                         Account recipient, double amount) {
        return new TransferResult(true, null, senderTx, recipientTx, recipient, amount);
    }

    public static TransferResult failure(String message) {
        return new TransferResult(false, message, null, null, null, 0);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Transaction getSenderTransaction() {
        return senderTransaction;
    }

    public Transaction getRecipientTransaction() {
        return recipientTransaction;
    }

    public Account getRecipientAccount() {
        return recipientAccount;
    }

    public double getAmount() {
        return amount;
    }
}
