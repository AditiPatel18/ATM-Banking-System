package com.atm.ui.components;

import com.atm.ui.theme.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Non-blocking toast-style notification anchored to a parent window.
 */
public final class ToastNotification {
    public enum Type { SUCCESS, ERROR, INFO }

    private ToastNotification() {
    }

    public static void show(Component parent, String message, Type type) {
        Window window = SwingUtilities.getWindowAncestor(parent);
        if (window == null) {
            return;
        }

        Color bg = switch (type) {
            case SUCCESS -> new Color(0xE8F5E9);
            case ERROR -> new Color(0xFFEBEE);
            case INFO -> new Color(0xE3F2FD);
        };
        Color border = switch (type) {
            case SUCCESS -> UITheme.SUCCESS;
            case ERROR -> UITheme.ERROR;
            case INFO -> UITheme.PRIMARY;
        };
        Color text = switch (type) {
            case SUCCESS -> new Color(0x1B5E20);
            case ERROR -> new Color(0xB71C1C);
            case INFO -> UITheme.PRIMARY_DARK;
        };

        JWindow toast = new JWindow(window);
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bg);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border, 2),
                new EmptyBorder(14, 20, 14, 20)));

        JLabel label = new JLabel("<html><body style='width:320px'>" + message + "</body></html>");
        label.setFont(UITheme.BODY_FONT);
        label.setForeground(text);
        panel.add(label, BorderLayout.CENTER);
        toast.setContentPane(panel);
        toast.pack();

        Point loc = window.getLocationOnScreen();
        Dimension win = window.getSize();
        Dimension toastSize = toast.getSize();
        int x = loc.x + win.width - toastSize.width - 24;
        int y = loc.y + 72;
        toast.setLocation(x, y);
        toast.setVisible(true);

        Timer timer = new Timer(3500, e -> {
            toast.setVisible(false);
            toast.dispose();
        });
        timer.setRepeats(false);
        timer.start();
    }

    public static void success(Component parent, String message) {
        show(parent, message, Type.SUCCESS);
    }

    public static void error(Component parent, String message) {
        show(parent, message, Type.ERROR);
    }

    public static void info(Component parent, String message) {
        show(parent, message, Type.INFO);
    }
}
