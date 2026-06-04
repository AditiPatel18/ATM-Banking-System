package com.atm.ui.dialogs;

import com.atm.model.Transaction;
import com.atm.service.ATMService;
import com.atm.ui.theme.UITheme;
import com.atm.util.ReceiptGenerator;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog displaying a printable ATM receipt.
 */
public class ReceiptDialog extends JDialog {
    public static void show(Window parent, Transaction transaction, ATMService atmService) {
        String holder = atmService.getCurrentAccount()
                .map(a -> a.getAccountHolderName())
                .orElse("Customer");
        String userId = atmService.getCurrentUser()
                .map(u -> u.getUserId())
                .orElse("");

        String receipt = ReceiptGenerator.generate(transaction, holder, userId);
        new ReceiptDialog(parent, receipt).setVisible(true);
    }

    private ReceiptDialog(Window parent, String receiptText) {
        super(parent, "Transaction Receipt", ModalityType.APPLICATION_MODAL);
        initDialog(receiptText);
    }

    private void initDialog(String receiptText) {
        setSize(420, 420);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JTextArea area = new JTextArea(receiptText);
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setEditable(false);
        area.setBackground(UITheme.CARD);
        area.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        content.setBackground(UITheme.CARD);
        content.add(scroll, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttons.setOpaque(false);
        JButton print = UITheme.createSecondaryButton("Print");
        print.addActionListener(e -> {
            try {
                area.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Print failed: " + ex.getMessage());
            }
        });
        JButton close = UITheme.createPrimaryButton("Close");
        close.addActionListener(e -> dispose());
        buttons.add(print);
        buttons.add(close);
        content.add(buttons, BorderLayout.SOUTH);

        add(content);
    }
}
