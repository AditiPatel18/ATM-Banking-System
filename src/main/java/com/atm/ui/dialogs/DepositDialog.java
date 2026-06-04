package com.atm.ui.dialogs;

import com.atm.model.Transaction;
import com.atm.service.ATMService;
import com.atm.ui.components.ToastNotification;
import com.atm.ui.theme.UITheme;
import com.atm.util.CurrencyUtil;
import com.atm.util.ValidationResult;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog for cash deposit.
 */
public class DepositDialog extends BaseFormDialog {
    private final ATMService atmService;
    private final JTextField amountField;

    public DepositDialog(Window parent, ATMService atmService) {
        super(parent, "Deposit Cash", 440, 340);
        this.atmService = atmService;
        this.amountField = UITheme.createTextField();
        initForm();
    }

    @Override
    protected void buildForm() {
        addHint("Current balance: <b>" + CurrencyUtil.format(atmService.getCurrentBalance()) + "</b>");
        addField("Deposit Amount ($)", "e.g. 250.00", amountField);
    }

    @Override
    protected void buildButtons() {
        JButton cancel = UITheme.createSecondaryButton("Cancel");
        cancel.addActionListener(e -> dispose());
        JButton confirm = UITheme.createActionButton("Deposit", UITheme.SUCCESS);
        confirm.addActionListener(e -> processDeposit());
        buttonPanel.add(cancel);
        buttonPanel.add(confirm);
    }

    private void processDeposit() {
        if (!CurrencyUtil.isValidAmount(amountField.getText())) {
            ToastNotification.error(this, "Please enter a valid positive amount.");
            return;
        }

        double amount = CurrencyUtil.parseAmount(amountField.getText());
        String userId = atmService.getCurrentUser().map(u -> u.getUserId()).orElse("");
        ValidationResult result = atmService.getTransactionManager().deposit(userId, amount);

        if (result.isValid()) {
            Transaction tx = atmService.getLastTransaction();
            Window win = getOwner();
            dispose();
            ToastNotification.success(win != null ? win : this,
                    "Deposit successful: " + CurrencyUtil.format(amount));
            if (tx != null && win != null) {
                ReceiptDialog.show(win, tx, atmService);
            }
        } else {
            ToastNotification.error(this, result.getMessage());
        }
    }
}
