package com.atm;

import com.atm.service.ATMService;
import com.atm.ui.ATMApplication;
import com.atm.ui.LafSetup;

import javax.swing.*;

/**
 * Application entry point for the ATM Banking System.
 */
public class ATM {
    public static void main(String[] args) {
        LafSetup.install();
        SwingUtilities.invokeLater(() -> {
            try {
                ATMService atmService = new ATMService();
                new ATMApplication(atmService);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Failed to start ATM: " + e.getMessage(),
                        "Startup Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
