package com.atm.ui.dialogs;

import com.atm.model.Account;
import com.atm.service.ATMService;
import com.atm.service.TransferResult;
import com.atm.ui.components.ToastNotification;
import com.atm.ui.theme.UITheme;
import com.atm.util.CurrencyUtil;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.Optional;

/**
 * Transfer funds dialog with recipient lookup and validation.
 */
public class TransferDialog extends BaseFormDialog {
    private final ATMService atmService;
    private final JTextField recipientField;
    private final JTextField amountField;
    private final JLabel recipientPreview;
    private final JLabel balanceHint;

    public TransferDialog(Window parent, ATMService atmService) {
        super(parent, "Transfer Money", 480, 480);
        this.atmService = atmService;
        this.recipientField = UITheme.createTextField();
        this.amountField = UITheme.createTextField();
        this.recipientPreview = new JLabel(" ");
        this.balanceHint = new JLabel(" ");
        initForm();
    }

    @Override
    protected void buildForm() {
        double balance = atmService.getCurrentBalance();
        balanceHint.setText("Available: " + CurrencyUtil.format(balance));
        balanceHint.setFont(UITheme.SMALL_FONT);
        balanceHint.setForeground(UITheme.PRIMARY);
        balanceHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(balanceHint);
        formPanel.add(Box.createVerticalStrut(8));

        addHint("Enter <b>User ID</b> (1002) or <b>Account</b> (ACC-1002). Demo recipients: 1002, 1003.");

        addField("Recipient User ID or Account", "e.g. 1002 or ACC-1002", recipientField);
        addField("Amount ($)", "e.g. 500.00", amountField);

        recipientPreview.setFont(UITheme.BODY_FONT);
        recipientPreview.setForeground(UITheme.TEXT_SECONDARY);
        recipientPreview.setAlignmentX(Component.LEFT_ALIGNMENT);
        recipientPreview.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        formPanel.add(recipientPreview);

        recipientField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateRecipientPreview();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateRecipientPreview();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateRecipientPreview();
            }
        });
    }

    @Override
    protected void buildButtons() {
        JButton cancel = UITheme.createSecondaryButton("Cancel");
        cancel.addActionListener(e -> dispose());
        JButton confirm = UITheme.createActionButton("Confirm Transfer", UITheme.ACCENT);
        confirm.addActionListener(e -> processTransfer());
        buttonPanel.add(cancel);
        buttonPanel.add(confirm);
    }

    private void updateRecipientPreview() {
        String id = recipientField.getText().trim();
        if (id.isEmpty()) {
            recipientPreview.setText(" ");
            recipientPreview.setForeground(UITheme.TEXT_SECONDARY);
            return;
        }

        String currentUserId = atmService.getCurrentUser().map(u -> u.getUserId()).orElse("");
        Optional<Account> recipient = atmService.getTransactionManager().resolveRecipient(id);

        if (recipient.isEmpty()) {
            recipientPreview.setText("No account found for \"" + id + "\"");
            recipientPreview.setForeground(UITheme.ERROR);
            return;
        }

        Account acc = recipient.get();
        if (acc.getUserId().equals(currentUserId)) {
            recipientPreview.setText("Cannot transfer to your own account");
            recipientPreview.setForeground(UITheme.ERROR);
            return;
        }

        recipientPreview.setText("Recipient: " + acc.getAccountHolderName()
                + " | " + acc.getAccountNumber()
                + " | Balance " + CurrencyUtil.format(acc.getBalance()));
        recipientPreview.setForeground(UITheme.SUCCESS);
    }

    private void processTransfer() {
        String recipient = recipientField.getText().trim();
        if (recipient.isEmpty()) {
            ToastNotification.error(this, "Please enter recipient User ID or account number.");
            recipientField.requestFocus();
            return;
        }

        if (!CurrencyUtil.isValidAmount(amountField.getText())) {
            ToastNotification.error(this, "Enter a valid amount greater than zero.");
            amountField.requestFocus();
            return;
        }

        double amount = CurrencyUtil.parseAmount(amountField.getText());
        TransferResult result = atmService.transfer(recipient, amount);

        if (result.isSuccess()) {
            Window parentWindow = getOwner();
            dispose();

            String msg = "Transferred " + CurrencyUtil.format(amount) + " to "
                    + result.getRecipientAccount().getAccountHolderName()
                    + ". New balance: " + CurrencyUtil.format(atmService.getCurrentBalance());

            Component toastParent = parentWindow != null ? parentWindow : this;
            ToastNotification.success(toastParent, msg);

            if (result.getSenderTransaction() != null) {
                ReceiptDialog.show(parentWindow, result.getSenderTransaction(), atmService);
            }
        } else {
            ToastNotification.error(this, result.getMessage());
        }
    }
}
