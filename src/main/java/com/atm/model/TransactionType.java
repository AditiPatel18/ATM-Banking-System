package com.atm.model;

/**
 * Types of banking transactions supported by the ATM.
 */
public enum TransactionType {
    DEPOSIT,
    WITHDRAWAL,
    TRANSFER_OUT,
    TRANSFER_IN,
    BALANCE_INQUIRY
}
