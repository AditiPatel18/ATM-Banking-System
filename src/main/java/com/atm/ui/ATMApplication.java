package com.atm.ui;

import com.atm.service.ATMService;
import com.atm.ui.theme.UITheme;

import javax.swing.*;
import java.awt.*;

/**
 * Main application window with login and dashboard views.
 */
public class ATMApplication extends JFrame {
    private final CardLayout cardLayout;
    private final JPanel mainPanel;
    private final LoginPanel loginPanel;
    private final DashboardPanel dashboardPanel;

    private static final String LOGIN = "login";
    private static final String DASHBOARD = "dashboard";

    public ATMApplication(ATMService atmService) {
        this.cardLayout = new CardLayout();
        this.mainPanel = new JPanel(cardLayout);
        this.loginPanel = new LoginPanel(atmService, this::showDashboard);
        this.dashboardPanel = new DashboardPanel(atmService, this::showLogin);

        setTitle("Secure Bank ATM");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 680));

        UITheme.styleRootPanel(mainPanel);
        mainPanel.setPreferredSize(new Dimension(1100, 680));

        loginPanel.setName(LOGIN);
        dashboardPanel.setName(DASHBOARD);

        mainPanel.add(loginPanel, LOGIN);
        mainPanel.add(dashboardPanel, DASHBOARD);

        setContentPane(mainPanel);
        getContentPane().setBackground(UITheme.BACKGROUND);

        pack();
        setSize(1100, 680);
        setLocationRelativeTo(null);

        showLogin();
        setVisible(true);
    }

    private void showDashboard() {
        dashboardPanel.onShow();
        cardLayout.show(mainPanel, DASHBOARD);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private void showLogin() {
        dashboardPanel.onHide();
        loginPanel.reset();
        cardLayout.show(mainPanel, LOGIN);
        mainPanel.revalidate();
        mainPanel.repaint();
    }
}
