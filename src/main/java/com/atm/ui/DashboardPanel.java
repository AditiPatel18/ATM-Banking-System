package com.atm.ui;

import com.atm.model.Account;
import com.atm.model.User;
import com.atm.service.ATMService;
import com.atm.service.TransactionManager;
import com.atm.ui.components.MessageDialog;
import com.atm.ui.dialogs.*;
import com.atm.ui.theme.UITheme;
import com.atm.util.CurrencyUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Optional;

/**
 * Banking dashboard with sidebar navigation and quick actions.
 */
public class DashboardPanel extends JPanel {
    private final ATMService atmService;
    private final Runnable onLogout;
    private final JLabel welcomeLabel;
    private final JLabel balanceLabel;
    private final JLabel accountLabel;
    private final JLabel sessionLabel;
    private final Timer sessionTimer;

    public DashboardPanel(ATMService atmService, Runnable onLogout) {
        this.atmService = atmService;
        this.onLogout = onLogout;
        this.welcomeLabel = new JLabel("Welcome");
        this.balanceLabel = new JLabel("$0.00");
        this.accountLabel = new JLabel("");
        this.sessionLabel = new JLabel("");

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(1100, 680));
        UITheme.styleRootPanel(this);

        sessionTimer = new Timer(1000, e -> updateSessionDisplay());
        buildUI();
    }

    private void buildUI() {
        add(createSidebar(), BorderLayout.WEST);
        add(createMainArea(), BorderLayout.CENTER);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(new EmptyBorder(24, 16, 24, 16));

        JLabel brand = new JLabel("Secure Bank");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(4));
        JLabel sub = new JLabel("ATM Dashboard");
        sub.setFont(UITheme.SMALL_FONT);
        sub.setForeground(new Color(255, 255, 255, 160));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(sub);
        sidebar.add(Box.createVerticalStrut(28));

        sidebar.add(navItem("Dashboard", true, null));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navItem("Withdraw", false, this::openWithdraw));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navItem("Deposit", false, this::openDeposit));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navItem("Transfer", false, this::openTransfer));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navItem("History", false, this::openHistory));
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(navItem("Logout", false, this::logout));

        return sidebar;
    }

    private JPanel navItem(String text, boolean active, Runnable action) {
        JPanel item = new JPanel(new BorderLayout());
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setBorder(new EmptyBorder(10, 14, 10, 14));
        item.setBackground(active ? new Color(255, 255, 255, 30) : UITheme.SIDEBAR);
        item.setOpaque(true);
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.BODY_FONT);
        lbl.setForeground(Color.WHITE);
        item.add(lbl, BorderLayout.CENTER);

        if (!active && action != null) {
            MouseAdapter ma = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (checkSession()) {
                        action.run();
                    }
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    item.setBackground(new Color(255, 255, 255, 20));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    item.setBackground(UITheme.SIDEBAR);
                }
            };
            item.addMouseListener(ma);
            lbl.addMouseListener(ma);
        }
        return item;
    }

    private JPanel createMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setOpaque(false);
        main.add(createTopBar(), BorderLayout.NORTH);
        main.add(createContent(), BorderLayout.CENTER);
        main.add(createFooter(), BorderLayout.SOUTH);
        return main;
    }

    private JPanel createTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(20, 28, 0, 28));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        welcomeLabel.setFont(UITheme.HEADING_FONT);
        welcomeLabel.setForeground(UITheme.TEXT_PRIMARY);
        accountLabel.setFont(UITheme.SMALL_FONT);
        accountLabel.setForeground(UITheme.TEXT_SECONDARY);
        left.add(welcomeLabel);
        left.add(Box.createVerticalStrut(4));
        left.add(accountLabel);

        sessionLabel.setFont(UITheme.SMALL_FONT);
        sessionLabel.setForeground(UITheme.TEXT_SECONDARY);

        bar.add(left, BorderLayout.WEST);
        bar.add(sessionLabel, BorderLayout.EAST);
        return bar;
    }

    private JPanel createContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(20, 28, 16, 28));

        JPanel balanceCard = UITheme.createCard();
        balanceCard.setLayout(new BorderLayout(20, 0));
        balanceCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        balanceCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel balanceLeft = new JPanel();
        balanceLeft.setLayout(new BoxLayout(balanceLeft, BoxLayout.Y_AXIS));
        balanceLeft.setOpaque(false);
        JLabel balanceTitle = new JLabel("Available Balance");
        balanceTitle.setFont(UITheme.SMALL_FONT);
        balanceTitle.setForeground(UITheme.TEXT_SECONDARY);
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 40));
        balanceLabel.setForeground(UITheme.PRIMARY);
        balanceLeft.add(balanceTitle);
        balanceLeft.add(Box.createVerticalStrut(6));
        balanceLeft.add(balanceLabel);

        JPanel quick = new JPanel(new GridLayout(1, 4, 12, 0));
        quick.setOpaque(false);
        quick.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        quick.setAlignmentX(Component.LEFT_ALIGNMENT);
        quick.add(quickBtn("Withdraw", UITheme.WARNING, this::openWithdraw));
        quick.add(quickBtn("Deposit", UITheme.SUCCESS, this::openDeposit));
        quick.add(quickBtn("Transfer", UITheme.ACCENT, this::openTransfer));
        quick.add(quickBtn("Balance", UITheme.PRIMARY, this::openBalance));

        balanceCard.add(balanceLeft, BorderLayout.WEST);
        balanceCard.add(quick, BorderLayout.EAST);

        content.add(balanceCard);
        content.add(Box.createVerticalStrut(20));
        content.add(sectionLabel("Quick Actions"));
        content.add(Box.createVerticalStrut(12));
        content.add(createActionGrid());
        content.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(scroll, BorderLayout.CENTER);
        return wrap;
    }

    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.SUBHEADING_FONT);
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JButton quickBtn(String text, Color color, Runnable action) {
        JButton btn = UITheme.createActionButton(text, color);
        btn.addActionListener(e -> {
            if (checkSession()) {
                action.run();
            }
        });
        return btn;
    }

    private JPanel createActionGrid() {
        JPanel grid = new JPanel(new GridLayout(2, 3, 16, 16));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        grid.add(actionCard("Withdraw", "Get cash from your account", UITheme.WARNING, this::openWithdraw));
        grid.add(actionCard("Deposit", "Add money to your account", UITheme.SUCCESS, this::openDeposit));
        grid.add(actionCard("Transfer", "Send to another user", UITheme.ACCENT, this::openTransfer));
        grid.add(actionCard("Balance", "Check current balance", UITheme.PRIMARY, this::openBalance));
        grid.add(actionCard("History", "View all transactions", UITheme.PRIMARY_LIGHT, this::openHistory));
        grid.add(actionCard("Receipt", "Last transaction receipt", UITheme.TEXT_SECONDARY, this::showLastReceipt));

        return grid;
    }

    private JPanel actionCard(String title, String desc, Color accent, Runnable action) {
        JPanel card = UITheme.createCard();
        card.setLayout(new BorderLayout(0, 6));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel accentBar = new JPanel();
        accentBar.setPreferredSize(new Dimension(4, 0));
        accentBar.setBackground(accent);
        accentBar.setOpaque(true);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(UITheme.SUBHEADING_FONT);
        t.setForeground(accent);
        JLabel d = new JLabel("<html><body style='width:160px;color:#607D8B'>" + desc + "</body></html>");
        d.setFont(UITheme.SMALL_FONT);
        body.add(t);
        body.add(d);

        card.add(accentBar, BorderLayout.WEST);
        card.add(body, BorderLayout.CENTER);

        MouseAdapter hover = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(0xE3F2FD));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(UITheme.CARD);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (checkSession()) {
                    action.run();
                }
            }
        };
        card.addMouseListener(hover);
        return card;
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(0, 28, 16, 28));
        JLabel info = new JLabel("Limits: Daily withdrawal "
                + CurrencyUtil.format(TransactionManager.DAILY_WITHDRAWAL_LIMIT)
                + "  |  Max transaction " + CurrencyUtil.format(TransactionManager.MAX_SINGLE_TRANSACTION));
        info.setFont(UITheme.SMALL_FONT);
        info.setForeground(UITheme.TEXT_SECONDARY);
        footer.add(info);
        return footer;
    }

    public void onShow() {
        refresh();
        sessionTimer.start();
    }

    public void onHide() {
        sessionTimer.stop();
    }

    public void refresh() {
        atmService.refreshSession();
        Optional<User> user = atmService.getCurrentUser();
        Optional<Account> account = atmService.getCurrentAccount();

        user.ifPresent(u -> welcomeLabel.setText("Welcome, " + u.getFullName()));
        account.ifPresent(a -> {
            balanceLabel.setText(CurrencyUtil.format(a.getBalance()));
            accountLabel.setText("Account " + a.getAccountNumber() + "  |  User ID " + a.getUserId());
        });
        updateSessionDisplay();
        revalidate();
        repaint();
    }

    private void updateSessionDisplay() {
        if (!sessionTimer.isRunning()) {
            return;
        }
        int seconds = atmService.getAuthService().getSessionManager().getRemainingSeconds();
        sessionLabel.setText("Session expires in " + formatTime(seconds));

        if (atmService.getAuthService().getSessionManager().isExpired()) {
            sessionTimer.stop();
            MessageDialog.showInfo(this, "Session Expired",
                    "Your session has timed out. Please sign in again.");
            atmService.getAuthService().logout();
            onLogout.run();
        }
    }

    private String formatTime(int totalSeconds) {
        int min = totalSeconds / 60;
        int sec = totalSeconds % 60;
        return String.format("%d:%02d", min, sec);
    }

    private boolean checkSession() {
        if (!atmService.getAuthService().requireActiveSession()) {
            MessageDialog.showError(this, "Session expired. Please sign in again.");
            onLogout.run();
            return false;
        }
        return true;
    }

    private Window parentWindow() {
        return SwingUtilities.getWindowAncestor(this);
    }

    private void openWithdraw() {
        new WithdrawDialog(parentWindow(), atmService).setVisible(true);
        refresh();
    }

    private void openDeposit() {
        new DepositDialog(parentWindow(), atmService).setVisible(true);
        refresh();
    }

    private void openTransfer() {
        new TransferDialog(parentWindow(), atmService).setVisible(true);
        refresh();
    }

    private void openBalance() {
        new BalanceDialog(parentWindow(), atmService).setVisible(true);
        refresh();
    }

    private void openHistory() {
        new HistoryDialog(parentWindow(), atmService).setVisible(true);
    }

    private void showLastReceipt() {
        var tx = atmService.getLastTransaction();
        if (tx == null) {
            MessageDialog.showInfo(this, "No Receipt", "No recent transaction found.");
        } else {
            ReceiptDialog.show(parentWindow(), tx, atmService);
        }
    }

    private void logout() {
        if (MessageDialog.confirm(this, "Are you sure you want to logout?")) {
            atmService.getAuthService().logout();
            onLogout.run();
        }
    }

    public void stopTimer() {
        sessionTimer.stop();
    }
}
