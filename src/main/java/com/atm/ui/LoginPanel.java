package com.atm.ui;

import com.atm.service.ATMService;
import com.atm.ui.components.MessageDialog;
import com.atm.ui.theme.UITheme;
import com.atm.util.ValidationResult;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;

/**
 * Professional split-screen login panel.
 */
public class LoginPanel extends JPanel {
    private final ATMService atmService;
    private final Runnable onLoginSuccess;
    private final JTextField userIdField;
    private final JPasswordField pinField;

    public LoginPanel(ATMService atmService, Runnable onLoginSuccess) {
        this.atmService = atmService;
        this.onLoginSuccess = onLoginSuccess;
        this.userIdField = UITheme.createTextField();
        this.pinField = UITheme.createPasswordField();

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(1100, 680));
        UITheme.styleRootPanel(this);
        buildUI();
    }

    private void buildUI() {
        add(createBrandPanel(), BorderLayout.WEST);
        add(createFormPanel(), BorderLayout.CENTER);
        pinField.addActionListener(e -> attemptLogin());
    }

    private JPanel createBrandPanel() {
        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBackground(UITheme.SIDEBAR);
        brand.setPreferredSize(new Dimension(380, 650));
        brand.setBorder(new EmptyBorder(60, 40, 40, 40));

        JLabel bankIcon = new JLabel("SB");
        bankIcon.setFont(new Font("Segoe UI", Font.BOLD, 42));
        bankIcon.setForeground(Color.WHITE);
        bankIcon.setAlignmentX(Component.LEFT_ALIGNMENT);
        bankIcon.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 80), 2),
                new EmptyBorder(12, 20, 12, 20)));

        JLabel bankName = new JLabel("Secure Bank");
        bankName.setFont(new Font("Segoe UI", Font.BOLD, 32));
        bankName.setForeground(Color.WHITE);
        bankName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("<html>Your trusted partner<br>for secure banking</html>");
        tagline.setFont(UITheme.BODY_FONT);
        tagline.setForeground(new Color(255, 255, 255, 200));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        brand.add(bankIcon);
        brand.add(Box.createVerticalStrut(24));
        brand.add(bankName);
        brand.add(Box.createVerticalStrut(12));
        brand.add(tagline);
        brand.add(Box.createVerticalGlue());

        JLabel features = new JLabel("<html>"
                + "&#8226; 256-bit encrypted sessions<br>"
                + "&#8226; Real-time balance updates<br>"
                + "&#8226; Instant fund transfers</html>");
        features.setFont(UITheme.SMALL_FONT);
        features.setForeground(new Color(255, 255, 255, 180));
        features.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(features);

        return brand;
    }

    private JPanel createFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setOpaque(true);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setOpaque(true);
        card.setBorder(new EmptyBorder(40, 60, 40, 60));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 0, 8, 0);

        JLabel title = UITheme.createTitleLabel("Welcome Back");
        card.add(title, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 28, 0);
        JLabel subtitle = new JLabel("Sign in with your User ID and PIN");
        subtitle.setFont(UITheme.BODY_FONT);
        subtitle.setForeground(UITheme.TEXT_SECONDARY);
        card.add(subtitle, gbc);

        gbc.insets = new Insets(0, 0, 6, 0);
        gbc.gridy++;
        card.add(fieldLabel("User ID"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 16, 0);
        userIdField.setPreferredSize(new Dimension(320, 42));
        card.add(userIdField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(fieldLabel("PIN"), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 24, 0);
        pinField.setPreferredSize(new Dimension(320, 42));
        card.add(pinField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 20, 0);
        JButton loginBtn = UITheme.createPrimaryButton("Sign In");
        loginBtn.setPreferredSize(new Dimension(320, 46));
        loginBtn.addActionListener(e -> attemptLogin());
        card.add(loginBtn, gbc);

        gbc.gridy++;
        JPanel demoBox = new JPanel(new BorderLayout());
        demoBox.setBackground(new Color(0xE3F2FD));
        demoBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x90CAF9)),
                new EmptyBorder(12, 16, 12, 16)));
        JLabel demo = new JLabel("<html><b>Demo Accounts</b><br>"
                + "1001 / PIN 1234 &nbsp;&bull;&nbsp; "
                + "1002 / PIN 4321 &nbsp;&bull;&nbsp; "
                + "1003 / PIN 5678</html>");
        demo.setFont(UITheme.SMALL_FONT);
        demo.setForeground(UITheme.PRIMARY_DARK);
        demoBox.add(demo, BorderLayout.CENTER);
        card.add(demoBox, gbc);

        gbc.gridy++;
        gbc.weighty = 1;
        card.add(Box.createVerticalGlue(), gbc);

        GridBagConstraints outer = new GridBagConstraints();
        outer.gridx = 0;
        outer.gridy = 0;
        outer.anchor = GridBagConstraints.CENTER;
        form.add(card, outer);

        return form;
    }

    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.SUBHEADING_FONT);
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        return lbl;
    }

    private void attemptLogin() {
        char[] pin = pinField.getPassword();
        ValidationResult result = atmService.getAuthService()
                .login(userIdField.getText().trim(), pin);
        Arrays.fill(pin, '\0');
        pinField.setText("");

        if (result.isValid()) {
            userIdField.setText("");
            onLoginSuccess.run();
        } else {
            MessageDialog.showError(this, result.getMessage());
            pinField.requestFocus();
        }
    }

    public void reset() {
        userIdField.setText("");
        pinField.setText("");
        userIdField.requestFocus();
    }
}
