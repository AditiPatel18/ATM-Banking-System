package com.atm.util;

import com.atm.model.Transaction;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Generates formatted ATM receipts for completed transactions.
 */
public final class ReceiptGenerator {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ReceiptGenerator() {
    }

    public static String generate(Transaction transaction, String accountHolder, String userId) {
        StringBuilder sb = new StringBuilder();
        sb.append("══════════════════════════════════\n");
        sb.append("         SECURE BANK ATM\n");
        sb.append("══════════════════════════════════\n");
        sb.append("Date: ").append(LocalDateTime.now().format(DATE_FORMAT)).append("\n");
        sb.append("Transaction ID: ").append(transaction.getTransactionId()).append("\n");
        sb.append("Account Holder: ").append(accountHolder).append("\n");
        sb.append("User ID: ").append(userId).append("\n");
        sb.append("──────────────────────────────────\n");
        sb.append("Type: ").append(transaction.getTypeDisplay()).append("\n");
        if (transaction.getAmount() > 0) {
            sb.append("Amount: ").append(CurrencyUtil.format(transaction.getAmount())).append("\n");
        }
        if (transaction.getRelatedAccountId() != null) {
            sb.append("Related Account: ").append(transaction.getRelatedAccountId()).append("\n");
        }
        sb.append("Balance After: ").append(CurrencyUtil.format(transaction.getBalanceAfter())).append("\n");
        sb.append("Description: ").append(transaction.getDescription()).append("\n");
        sb.append("──────────────────────────────────\n");
        sb.append("     Thank you for banking with us!\n");
        sb.append("══════════════════════════════════\n");
        return sb.toString();
    }
}
