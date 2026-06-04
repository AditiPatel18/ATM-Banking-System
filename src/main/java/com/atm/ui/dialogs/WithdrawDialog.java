package com.atm.ui.dialogs;

import com.atm.model.Transaction;
import com.atm.service.ATMService;
import com.atm.service.TransactionManager;
import com.atm.ui.components.ToastNotification;
import com.atm.ui.theme.UITheme;
import com.atm.util.CurrencyUtil;
import com.atm.util.ValidationResult;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog for cash withdrawal with validation and receipt.
 */
public class WithdrawDialog extends BaseFormDialog {
    private final ATMService atmService;
    private final JTextField amountField;

    public WithdrawDialog(Window parent, ATMService atmService) {
        super(parent, "Withdraw Cash", 440, 360);
        this.atmService = atmService;
        this.amountField = UITheme.createTextField();
        initForm();
    }

    @Override
    protected void buildForm() {
        addHint("Daily limit: <b>" + CurrencyUtil.format(TransactionManager.DAILY_WITHDRAWAL_LIMIT)
                + "</b> | Available: <b>" + CurrencyUtil.format(atmService.getCurrentBalance()) + "</b>");
        addField("Withdrawal Amount ($)", "e.g. 100.00", amountField);
    }

    @Override
    protected void buildButtons() {
        JButton cancel = UITheme.createSecondaryButton("Cancel");
        cancel.addActionListener(e -> dispose());
        JButton confirm = UITheme.createActionButton("Withdraw", UITheme.WARNING);
        confirm.addActionListener(e -> processWithdraw());
        buttonPanel.add(cancel);
        buttonPanel.add(confirm);
    }

    private void processWithdraw() {
        if (!CurrencyUtil.isValidAmount(amountField.getText())) {
            ToastNotification.error(this, "Please enter a valid positive amount.");
            return;
        }

        double amount = CurrencyUtil.parseAmount(amountField.getText());
        String userId = atmService.getCurrentUser().map(u -> u.getUserId()).orElse("");
        ValidationResult result = atmService.getTransactionManager().withdraw(userId, amount);

        if (result.isValid()) {
            Transaction tx = atmService.getLastTransaction();
            Window win = getOwner();
            dispose();
            ToastNotification.success(win != null ? win : this,
                    "Withdrawal successful: " + CurrencyUtil.format(amount));
            if (tx != null && win != null) {
                ReceiptDialog.show(win, tx, atmService);
            }
        } else {
            ToastNotification.error(this, result.getMessage());
        }
    }
}
