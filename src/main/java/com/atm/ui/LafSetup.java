package com.atm.ui;

import com.formdev.flatlaf.FlatIntelliJLaf;

import javax.swing.*;

/**
 * Configures FlatLaf for a consistent, modern cross-platform appearance.
 */
public final class LafSetup {
    private LafSetup() {
    }

    public static void install() {
        try {
            FlatIntelliJLaf.setup();
            UIManager.put("Component.arc", 10);
            UIManager.put("Button.arc", 10);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("ScrollBar.width", 12);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.intercellSpacing", new java.awt.Dimension(0, 0));
            UIManager.put("Table.rowHeight", 32);
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }
    }
}
