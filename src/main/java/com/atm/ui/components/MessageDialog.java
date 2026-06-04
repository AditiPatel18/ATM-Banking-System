package com.atm.ui.components;

import com.atm.ui.theme.UITheme;

import javax.swing.*;
import java.awt.*;

/**
 * Styled message dialogs for success, error, and info.
 */
public final class MessageDialog {
    private MessageDialog() {
    }

    public static void showInfo(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showSuccess(Component parent, String message) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UITheme.CARD);
        JLabel label = new JLabel("<html><body style='width:280px'>" + message + "</body></html>");
        label.setFont(UITheme.BODY_FONT);
        panel.add(label, BorderLayout.CENTER);
        JOptionPane.showMessageDialog(parent, panel, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UITheme.CARD);
        JLabel label = new JLabel("<html><body style='width:280px;color:#C62828'>" + message + "</body></html>");
        label.setFont(UITheme.BODY_FONT);
        panel.add(label, BorderLayout.CENTER);
        JOptionPane.showMessageDialog(parent, panel, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
