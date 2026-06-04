package com.atm.ui.dialogs;

import com.atm.model.Transaction;
import com.atm.service.ATMService;
import com.atm.ui.theme.UITheme;
import com.atm.util.CurrencyUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

/**
 * Dialog showing transaction history in a table.
 */
public class HistoryDialog extends JDialog {
    public HistoryDialog(Window parent, ATMService atmService) {
        super(parent, "Transaction History", ModalityType.APPLICATION_MODAL);
        initDialog(atmService);
    }

    private void initDialog(ATMService atmService) {
        setSize(720, 480);
        setLocationRelativeTo(getParent());

        List<Transaction> transactions = atmService.getCurrentUserTransactions();

        String[] columns = {"ID", "Date/Time", "Type", "Amount", "Balance After", "Description"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Transaction tx : transactions) {
            String amount = tx.getAmount() > 0 ? CurrencyUtil.format(tx.getAmount()) : "-";
            model.addRow(new Object[]{
                    tx.getTransactionId(),
                    tx.getFormattedTimestamp(),
                    tx.getTypeDisplay(),
                    amount,
                    CurrencyUtil.format(tx.getBalanceAfter()),
                    tx.getDescription()
            });
        }

        JTable table = new JTable(model);
        table.setFont(UITheme.BODY_FONT);
        table.setRowHeight(28);
        table.setSelectionBackground(new Color(0xE3F2FD));
        table.getTableHeader().setFont(UITheme.SUBHEADING_FONT);
        table.getTableHeader().setBackground(UITheme.PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 36));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        content.setBackground(UITheme.CARD);

        JLabel count = new JLabel(transactions.size() + " transaction(s) found");
        count.setFont(UITheme.SMALL_FONT);
        count.setForeground(UITheme.TEXT_SECONDARY);
        content.add(count, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        JButton close = UITheme.createPrimaryButton("Close");
        close.addActionListener(e -> dispose());
        buttons.add(close);
        content.add(buttons, BorderLayout.SOUTH);

        add(content);
    }
}
