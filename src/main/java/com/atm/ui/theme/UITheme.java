package com.atm.ui.theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Centralized theme colors, fonts, and component styling.
 */
public final class UITheme {
    public static final Color PRIMARY = new Color(0x1565C0);
    public static final Color PRIMARY_DARK = new Color(0x0D47A1);
    public static final Color PRIMARY_LIGHT = new Color(0x42A5F5);
    public static final Color ACCENT = new Color(0x00838F);
    public static final Color SUCCESS = new Color(0x2E7D32);
    public static final Color ERROR = new Color(0xC62828);
    public static final Color WARNING = new Color(0xEF6C00);
    public static final Color BACKGROUND = new Color(0xECEFF1);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT_PRIMARY = new Color(0x263238);
    public static final Color TEXT_SECONDARY = new Color(0x607D8B);
    public static final Color BORDER = new Color(0xCFD8DC);
    public static final Color SIDEBAR = new Color(0x0D47A1);

    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font HEADING_FONT = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font SUBHEADING_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    private UITheme() {
    }

    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(SUBHEADING_FONT);
        btn.putClientProperty("JButton.buttonType", "default");
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(200, 44));
        return btn;
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(BODY_FONT);
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createActionButton(String text, Color bg) {
        JButton btn = createPrimaryButton(text);
        btn.setBackground(bg);
        return btn;
    }

    public static JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(BODY_FONT);
        field.setPreferredSize(new Dimension(280, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(8, 12, 8, 12)));
        return field;
    }

    public static JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(BODY_FONT);
        field.setPreferredSize(new Dimension(280, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(8, 12, 8, 12)));
        return field;
    }

    public static JLabel createTitleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    public static JLabel createHeadingLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(HEADING_FONT);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    public static JPanel createCard() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD);
        panel.setOpaque(true);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(16, 20, 16, 20)));
        return panel;
    }

    public static void styleRootPanel(JPanel panel) {
        panel.setOpaque(true);
        panel.setBackground(BACKGROUND);
    }
}
