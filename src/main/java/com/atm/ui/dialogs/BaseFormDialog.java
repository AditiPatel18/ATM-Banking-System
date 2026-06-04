package com.atm.ui.dialogs;

import com.atm.ui.theme.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Base class for consistent banking form dialogs.
 */
public abstract class BaseFormDialog extends JDialog {
    protected final JPanel formPanel;
    protected final JPanel buttonPanel;

    protected BaseFormDialog(Window parent, String title, int width, int height) {
        super(parent, title, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(width, height);
        setLocationRelativeTo(parent);
        setMinimumSize(new Dimension(width, height));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BACKGROUND);
        root.setBorder(new EmptyBorder(0, 0, 0, 0));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UITheme.HEADING_FONT);
        titleLabel.setForeground(Color.WHITE);
        header.add(titleLabel, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(UITheme.CARD);
        formPanel.setBorder(new EmptyBorder(24, 28, 16, 28));

        JScrollPane scroll = new JScrollPane(formPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setBackground(UITheme.CARD);
        root.add(scroll, BorderLayout.CENTER);

        buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttonPanel.setBackground(UITheme.CARD);
        buttonPanel.setBorder(new EmptyBorder(8, 28, 20, 28));

        JPanel buttonWrap = new JPanel(new BorderLayout());
        buttonWrap.setBackground(UITheme.CARD);
        buttonWrap.add(buttonPanel, BorderLayout.CENTER);
        root.add(buttonWrap, BorderLayout.SOUTH);

        add(root);
    }

    /** Call from subclass constructor after all fields are initialized. */
    protected final void initForm() {
        buildForm();
        buildButtons();
        revalidate();
        repaint();
    }

    protected abstract void buildForm();

    protected abstract void buildButtons();

    protected void addField(String label, String placeholder, JComponent field) {
        JPanel block = new JPanel();
        block.setLayout(new BoxLayout(block, BoxLayout.Y_AXIS));
        block.setOpaque(false);
        block.setAlignmentX(Component.LEFT_ALIGNMENT);
        block.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.SUBHEADING_FONT);
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        block.add(lbl);
        block.add(Box.createVerticalStrut(6));

        if (field instanceof JTextField tf && placeholder != null) {
            tf.putClientProperty("JTextField.placeholderText", placeholder);
        } else if (field instanceof JPasswordField pf && placeholder != null) {
            pf.putClientProperty("JTextField.placeholderText", placeholder);
        }

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        block.add(field);
        block.add(Box.createVerticalStrut(16));
        formPanel.add(block);
    }

    protected void addHint(String html) {
        JLabel hint = new JLabel("<html>" + html + "</html>");
        hint.setFont(UITheme.SMALL_FONT);
        hint.setForeground(UITheme.TEXT_SECONDARY);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        hint.setBorder(new EmptyBorder(0, 0, 12, 0));
        formPanel.add(hint);
    }

    protected void addInfoBox(String html, Color bg, Color borderColor) {
        JPanel box = new JPanel(new BorderLayout());
        box.setBackground(bg);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                new EmptyBorder(12, 14, 12, 14)));
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        JLabel lbl = new JLabel("<html>" + html + "</html>");
        lbl.setFont(UITheme.SMALL_FONT);
        box.add(lbl, BorderLayout.CENTER);
        formPanel.add(box);
        formPanel.add(Box.createVerticalStrut(12));
    }
}
