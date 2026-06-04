package com.atm.ui.dialogs;

import com.atm.model.Transaction;
import com.atm.service.ATMService;
import com.atm.ui.theme.UITheme;
import com.atm.util.CurrencyUtil;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog displaying current account balance.
 */
public class BalanceDialog extends JDialog {
    public BalanceDialog(Window parent, ATMService atmService) {
        super(parent, "Balance Inquiry", ModalityType.APPLICATION_MODAL);
        initDialog(atmService);
    }

    private void initDialog(ATMService atmService) {
        setSize(380, 220);
        setLocationRelativeTo(getParent());
        setResizable(false);

        String userId = atmService.getCurrentUser().map(u -> u.getUserId()).orElse("");
        double balance = atmService.getTransactionManager().getBalance(userId);
        Transaction tx = atmService.getTransactionManager().recordBalanceInquiry(userId);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        content.setBackground(UITheme.CARD);

        JLabel title = new JLabel("Current Balance", SwingConstants.CENTER);
        title.setFont(UITheme.SUBHEADING_FONT);
        title.setForeground(UITheme.TEXT_SECONDARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel amount = new JLabel(CurrencyUtil.format(balance), SwingConstants.CENTER);
        amount.setFont(new Font("Segoe UI", Font.BOLD, 36));
        amount.setForeground(UITheme.PRIMARY);
        amount.setAlignmentX(Component.CENTER_ALIGNMENT);

        atmService.getCurrentAccount().ifPresent(acc -> {
            JLabel account = new JLabel("Account: " + acc.getAccountNumber(), SwingConstants.CENTER);
            account.setFont(UITheme.SMALL_FONT);
            account.setForeground(UITheme.TEXT_SECONDARY);
            account.setAlignmentX(Component.CENTER_ALIGNMENT);
            content.add(account);
            content.add(Box.createVerticalStrut(8));
        });

        content.add(title);
        content.add(Box.createVerticalStrut(12));
        content.add(amount);
        content.add(Box.createVerticalStrut(20));

        JButton close = UITheme.createPrimaryButton("Close");
        close.setAlignmentX(Component.CENTER_ALIGNMENT);
        close.addActionListener(e -> {
            if (tx != null) {
                ReceiptDialog.show(SwingUtilities.getWindowAncestor(BalanceDialog.this), tx, atmService);
            }
            dispose();
        });
        content.add(close);

        add(content);
    }
}
