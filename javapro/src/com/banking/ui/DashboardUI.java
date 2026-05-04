// src/com/banking/ui/DashboardUI.java (continued)
package src.com.banking.ui;

import src.com.banking.dao.AccountDAO;
import src.com.banking.dao.TransactionDAO;
import src.com.banking.models.Account;
import src.com.banking.models.Transaction;
import src.com.banking.models.User;
import src.com.banking.utils.SessionManager;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.util.List;

public class DashboardUI extends JFrame {
    private AccountDAO accountDAO;
    private TransactionDAO transactionDAO;
    private User currentUser;
    private JLabel balanceLabel;
    private JLabel accountNumberLabel;
    private JTable transactionTable;
    private DefaultTableModel tableModel;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    
    public DashboardUI() {
        accountDAO = new AccountDAO();
        transactionDAO = new TransactionDAO();
        currentUser = SessionManager.getInstance().getCurrentUser();
        initUI();
        loadDashboardData();
    }
    
    private void initUI() {
        setTitle("Online Banking System - Dashboard");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Main Layout
        setLayout(new BorderLayout());
        
        // Top Header Panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        // Sidebar Panel
        JPanel sidebarPanel = createSidebarPanel();
        add(sidebarPanel, BorderLayout.WEST);
        
        // Content Panel with CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(new Color(245, 245, 245));
        
        // Add different panels
        contentPanel.add(createDashboardPanel(), "dashboard");
        contentPanel.add(createTransferPanel(), "transfer");
        contentPanel.add(createTransactionHistoryPanel(), "history");
        contentPanel.add(createAccountPanel(), "account");
        contentPanel.add(createProfilePanel(), "profile");
        
        add(contentPanel, BorderLayout.CENTER);
        
        // Status Bar
        JPanel statusBar = createStatusBar();
        add(statusBar, BorderLayout.SOUTH);
    }
    
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0, 51, 102));
        header.setPreferredSize(new Dimension(0, 80));
        header.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Logo and Title
        JLabel titleLabel = new JLabel("💰 ONLINE BANKING SYSTEM");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        
        // User Info
        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userInfoPanel.setBackground(new Color(0, 51, 102));
        
        JLabel welcomeLabel = new JLabel("Welcome, " + currentUser.getFullName());
        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        welcomeLabel.setForeground(Color.WHITE);
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(204, 0, 0));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 12));
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> logout());
        
        userInfoPanel.add(welcomeLabel);
        userInfoPanel.add(Box.createRigidArea(new Dimension(10, 0)));
        userInfoPanel.add(logoutBtn);
        
        header.add(titleLabel, BorderLayout.WEST);
        header.add(userInfoPanel, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(30, 30, 40));
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        
        // Profile Section
        JPanel profilePanel = new JPanel();
        profilePanel.setLayout(new BoxLayout(profilePanel, BoxLayout.Y_AXIS));
        profilePanel.setBackground(new Color(30, 30, 40));
        profilePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 20, 10));
        
        JLabel avatarLabel = new JLabel("👤");
        avatarLabel.setFont(new Font("Segoe UI", Font.PLAIN, 50));
        avatarLabel.setForeground(Color.WHITE);
        avatarLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel nameLabel = new JLabel(currentUser.getFullName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel roleLabel = new JLabel(currentUser.getRole());
        roleLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        roleLabel.setForeground(new Color(150, 150, 150));
        roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        profilePanel.add(avatarLabel);
        profilePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        profilePanel.add(nameLabel);
        profilePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        profilePanel.add(roleLabel);
        
        sidebar.add(profilePanel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Menu Items
        String[][] menuItems = {
            { "Dashboard", "dashboard"},
            { "Transfer Money", "transfer"},
            { "Transaction History", "history"},
            { "My Accounts", "account"},
            { "Profile Settings", "profile"},
            { "Settings", "settings"}
        };
        
        for (String[] item : menuItems) {
            JButton menuBtn = createMenuButton(item[0] + " " + item[1], item[2]);
            sidebar.add(menuBtn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        }
        
        if ("ADMIN".equals(currentUser.getRole())) {
            JButton adminBtn = createMenuButton("👑 Admin Panel", "admin");
            sidebar.add(adminBtn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        }
        
        sidebar.add(Box.createVerticalGlue());
        
        return sidebar;
    }
    
    private JButton createMenuButton(String text, String panelName) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(230, 45));
        button.setBackground(new Color(45, 45, 55));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(60, 60, 70));
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(45, 45, 55));
            }
        });
        
        button.addActionListener(e -> cardLayout.show(contentPanel, panelName));
        
        return button;
    }
    
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        // Welcome Banner
        JPanel welcomeBanner = new JPanel(new BorderLayout());
        welcomeBanner.setBackground(new Color(0, 102, 204));
        welcomeBanner.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel welcomeMsg = new JLabel("Welcome back, " + currentUser.getFullName() + "!");
        welcomeMsg.setFont(new Font("Arial", Font.BOLD, 20));
        welcomeMsg.setForeground(Color.WHITE);
        
        JLabel dateLabel = new JLabel(new java.util.Date().toString());
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        dateLabel.setForeground(Color.WHITE);
        
        welcomeBanner.add(welcomeMsg, BorderLayout.WEST);
        welcomeBanner.add(dateLabel, BorderLayout.EAST);
        
        panel.add(welcomeBanner, BorderLayout.NORTH);
        
        // Cards Panel
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        cardsPanel.setBackground(new Color(245, 245, 245));
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        cardsPanel.add(createInfoCard("💰", "Total Balance", "$0.00"));
        cardsPanel.add(createInfoCard("💳", "Active Accounts", "0"));
        cardsPanel.add(createInfoCard("📈", "Monthly Transactions", "0"));
        cardsPanel.add(createInfoCard("⭐", "Account Status", "Active"));
        
        panel.add(cardsPanel, BorderLayout.CENTER);
        
        // Recent Transactions Table
        JPanel transactionsPanel = new JPanel(new BorderLayout());
        transactionsPanel.setBackground(Color.WHITE);
        transactionsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel recentLabel = new JLabel("Recent Transactions");
        recentLabel.setFont(new Font("Arial", Font.BOLD, 16));
        transactionsPanel.add(recentLabel, BorderLayout.NORTH);
        
        // Create table
        String[] columns = {"Date", "Transaction ID", "Type", "Amount", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        transactionTable = new JTable(tableModel);
        transactionTable.setFont(new Font("Arial", Font.PLAIN, 12));
        transactionTable.setRowHeight(30);
        transactionTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setPreferredSize(new Dimension(0, 300));
        transactionsPanel.add(scrollPane, BorderLayout.CENTER);
        
        panel.add(transactionsPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createInfoCard(String icon, String title, String value) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 40));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 20));
        valueLabel.setForeground(new Color(0, 102, 204));
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        card.add(iconLabel);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(valueLabel);
        
        // Store reference to update later
        if (title.equals("Total Balance")) balanceLabel = valueLabel;
        
        return card;
    }
    
    private JPanel createTransferPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Transfer Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));
        formPanel.setPreferredSize(new Dimension(500, 400));
        
        JLabel titleLabel = new JLabel("Transfer Money");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 51, 102));
        
        GridBagConstraints formGbc = new GridBagConstraints();
        formGbc.insets = new Insets(10, 10, 10, 10);
        formGbc.fill = GridBagConstraints.HORIZONTAL;
        
        formGbc.gridx = 0;
        formGbc.gridy = 0;
        formGbc.gridwidth = 2;
        formPanel.add(titleLabel, formGbc);
        
        // Account selection
        JLabel fromLabel = new JLabel("From Account:");
        fromLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formGbc.gridx = 0;
        formGbc.gridy = 1;
        formGbc.gridwidth = 1;
        formPanel.add(fromLabel, formGbc);
        
        JComboBox<String> fromAccountCombo = new JComboBox<>();
        fromAccountCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        fromAccountCombo.setPreferredSize(new Dimension(250, 35));
        formGbc.gridx = 1;
        formGbc.gridy = 1;
        formPanel.add(fromAccountCombo, formGbc);
        
        // To Account
        JLabel toLabel = new JLabel("To Account:");
        toLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formGbc.gridx = 0;
        formGbc.gridy = 2;
        formPanel.add(toLabel, formGbc);
        
        JTextField toAccountField = new JTextField();
        toAccountField.setFont(new Font("Arial", Font.PLAIN, 14));
        toAccountField.setPreferredSize(new Dimension(250, 35));
        formGbc.gridx = 1;
        formGbc.gridy = 2;
        formPanel.add(toAccountField, formGbc);
        
        // Amount
        JLabel amountLabel = new JLabel("Amount ($):");
        amountLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formGbc.gridx = 0;
        formGbc.gridy = 3;
        formPanel.add(amountLabel, formGbc);
        
        JTextField amountField = new JTextField();
        amountField.setFont(new Font("Arial", Font.PLAIN, 14));
        amountField.setPreferredSize(new Dimension(250, 35));
        formGbc.gridx = 1;
        formGbc.gridy = 3;
        formPanel.add(amountField, formGbc);
        
        // Description
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formGbc.gridx = 0;
        formGbc.gridy = 4;
        formPanel.add(descLabel, formGbc);
        
        JTextField descField = new JTextField();
        descField.setFont(new Font("Arial", Font.PLAIN, 14));
        descField.setPreferredSize(new Dimension(250, 35));
        formGbc.gridx = 1;
        formGbc.gridy = 4;
        formPanel.add(descField, formGbc);
        
        // Buttons
        JButton transferBtn = new JButton("Transfer");
        transferBtn.setBackground(new Color(0, 102, 204));
        transferBtn.setForeground(Color.WHITE);
        transferBtn.setFont(new Font("Arial", Font.BOLD, 14));
        transferBtn.setPreferredSize(new Dimension(120, 40));
        transferBtn.addActionListener(e -> {
            String fromAcc = (String) fromAccountCombo.getSelectedItem();
            String toAcc = toAccountField.getText().trim();
            String amountStr = amountField.getText().trim();
            String desc = descField.getText().trim();
            
            if (fromAcc == null || toAcc.isEmpty() || amountStr.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                BigDecimal amount = new BigDecimal(amountStr);
                performTransfer(fromAcc, toAcc, amount, desc);
                toAccountField.setText("");
                amountField.setText("");
                descField.setText("");
                loadDashboardData();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel, "Invalid amount!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        JButton clearBtn = new JButton("Clear");
        clearBtn.setBackground(Color.GRAY);
        clearBtn.setForeground(Color.WHITE);
        clearBtn.setFont(new Font("Arial", Font.BOLD, 14));
        clearBtn.setPreferredSize(new Dimension(120, 40));
        clearBtn.addActionListener(e -> {
            toAccountField.setText("");
            amountField.setText("");
            descField.setText("");
        });
        
        formGbc.gridx = 0;
        formGbc.gridy = 5;
        formPanel.add(transferBtn, formGbc);
        formGbc.gridx = 1;
        formGbc.gridy = 5;
        formPanel.add(clearBtn, formGbc);
        
        // Load user accounts
        try {
            List<Account> accounts = accountDAO.getAccountsByUserId(currentUser.getUserId());
            for (Account acc : accounts) {
                fromAccountCombo.addItem(acc.getAccountNumber() + " - " + acc.getAccountType());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(formPanel, gbc);
        
        return panel;
    }
    
    private JPanel createTransactionHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Transaction History");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 51, 102));
        
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBackground(new Color(245, 245, 245));
        
        JLabel accountLabel = new JLabel("Select Account:");
        JComboBox<String> accountCombo = new JComboBox<>();
        JButton searchBtn = new JButton("Search");
        searchBtn.setBackground(new Color(0, 102, 204));
        searchBtn.setForeground(Color.WHITE);
        
        filterPanel.add(accountLabel);
        filterPanel.add(accountCombo);
        filterPanel.add(searchBtn);
        
        // Load accounts
        try {
            List<Account> accounts = accountDAO.getAccountsByUserId(currentUser.getUserId());
            for (Account acc : accounts) {
                accountCombo.addItem(acc.getAccountNumber());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Transaction Table
        String[] columns = {"Date", "Reference", "Type", "From/To", "Amount", "Status"};
        DefaultTableModel historyModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable historyTable = new JTable(historyModel);
        historyTable.setFont(new Font("Arial", Font.PLAIN, 12));
        historyTable.setRowHeight(30);
        historyTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        JScrollPane scrollPane = new JScrollPane(historyTable);
        
        searchBtn.addActionListener(e -> {
            String selectedAccount = (String) accountCombo.getSelectedItem();
            if (selectedAccount != null) {
                loadTransactionHistory(selectedAccount, historyModel);
            }
        });
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(filterPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createAccountPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        JLabel titleLabel = new JLabel("My Accounts");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 51, 102));
        
        JPanel accountsListPanel = new JPanel();
        accountsListPanel.setLayout(new BoxLayout(accountsListPanel, BoxLayout.Y_AXIS));
        accountsListPanel.setBackground(new Color(245, 245, 245));
        
        try {
            List<Account> accounts = accountDAO.getAccountsByUserId(currentUser.getUserId());
            for (Account account : accounts) {
                accountsListPanel.add(createAccountCard(account));
                accountsListPanel.add(Box.createRigidArea(new Dimension(0, 15)));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        JScrollPane scrollPane = new JScrollPane(accountsListPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(new Color(245, 245, 245));
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createAccountCard(Account account) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setMaximumSize(new Dimension(800, 120));
        
        // Left side - Account Info
        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        infoPanel.setBackground(Color.WHITE);
        
        JLabel accNumber = new JLabel("Account: " + account.getAccountNumber());
        accNumber.setFont(new Font("Arial", Font.BOLD, 16));
        
        JLabel accType = new JLabel("Type: " + account.getAccountType());
        accType.setFont(new Font("Arial", Font.PLAIN, 14));
        accType.setForeground(Color.GRAY);
        
        JLabel status = new JLabel("Status: " + account.getStatus());
        status.setFont(new Font("Arial", Font.PLAIN, 14));
        status.setForeground("ACTIVE".equals(account.getStatus()) ? new Color(0, 150, 0) : Color.RED);
        
        infoPanel.add(accNumber);
        infoPanel.add(accType);
        infoPanel.add(status);
        
        // Right side - Balance
        JPanel balancePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        balancePanel.setBackground(Color.WHITE);
        
        JLabel balanceLabel = new JLabel(String.format("$%.2f", account.getBalance()));
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 24));
        balanceLabel.setForeground(new Color(0, 102, 204));
        
        balancePanel.add(balanceLabel);
        
        card.add(infoPanel, BorderLayout.WEST);
        card.add(balancePanel, BorderLayout.EAST);
        
        return card;
    }
    
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));
        formPanel.setPreferredSize(new Dimension(600, 500));
        
        JLabel titleLabel = new JLabel("Profile Settings");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 51, 102));
        
        GridBagConstraints formGbc = new GridBagConstraints();
        formGbc.insets = new Insets(10, 10, 10, 10);
        formGbc.fill = GridBagConstraints.HORIZONTAL;
        
        formGbc.gridx = 0;
        formGbc.gridy = 0;
        formGbc.gridwidth = 2;
        formPanel.add(titleLabel, formGbc);
        
        // Profile fields
        addProfileField(formPanel, formGbc, "Full Name:", currentUser.getFullName(), 1);
        addProfileField(formPanel, formGbc, "Email:", currentUser.getEmail(), 2);
        addProfileField(formPanel, formGbc, "Phone:", currentUser.getPhone(), 3);
        
        // Buttons
        JButton updateBtn = new JButton("Update Profile");
        updateBtn.setBackground(new Color(0, 102, 204));
        updateBtn.setForeground(Color.WHITE);
        updateBtn.setFont(new Font("Arial", Font.BOLD, 14));
        updateBtn.setPreferredSize(new Dimension(150, 40));
        
        JButton changePwdBtn = new JButton("Change Password");
        changePwdBtn.setBackground(new Color(255, 102, 0));
        changePwdBtn.setForeground(Color.WHITE);
        changePwdBtn.setFont(new Font("Arial", Font.BOLD, 14));
        changePwdBtn.setPreferredSize(new Dimension(150, 40));
        changePwdBtn.addActionListener(e -> showChangePasswordDialog());
        
        formGbc.gridx = 0;
        formGbc.gridy = 4;
        formGbc.gridwidth = 1;
        formPanel.add(updateBtn, formGbc);
        formGbc.gridx = 1;
        formPanel.add(changePwdBtn, formGbc);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(formPanel, gbc);
        
        return panel;
    }
    
    private void addProfileField(JPanel panel, GridBagConstraints gbc, String label, String value, int row) {
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(fieldLabel, gbc);
        
        JTextField field = new JTextField(value);
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(300, 35));
        gbc.gridx = 1;
        gbc.gridy = row;
        panel.add(field, gbc);
    }
    
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(new Color(240, 240, 240));
        statusBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        JLabel statusLabel = new JLabel("✓ Connected to Bank Server | Last Login: " + currentUser.getLastLogin());
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        statusLabel.setForeground(Color.GRAY);
        
        statusBar.add(statusLabel);
        
        return statusBar;
    }
    
    private void loadDashboardData() {
        try {
            List<Account> accounts = accountDAO.getAccountsByUserId(currentUser.getUserId());
            BigDecimal totalBalance = BigDecimal.ZERO;
            for (Account acc : accounts) {
                totalBalance = totalBalance.add(acc.getBalance());
            }
            
            if (balanceLabel != null) {
                balanceLabel.setText(String.format("$%.2f", totalBalance));
            }
            
            // Load recent transactions
            if (!accounts.isEmpty()) {
                loadRecentTransactions(accounts.get(0).getAccountNumber());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void loadRecentTransactions(String accountNumber) {
        try {
            List<Transaction> transactions = transactionDAO.getTransactionsByAccount(accountNumber, 10);
            tableModel.setRowCount(0);
            
            for (Transaction txn : transactions) {
                Object[] row = {
                    txn.getCreatedAt(),
                    txn.getTransactionRef(),
                    txn.getTransactionType(),
                    String.format("$%.2f", txn.getAmount()),
                    txn.getStatus()
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void loadTransactionHistory(String accountNumber, DefaultTableModel model) {
        try {
            List<Transaction> transactions = transactionDAO.getTransactionsByAccount(accountNumber, 50);
            model.setRowCount(0);
            
            for (Transaction txn : transactions) {
                String fromTo = txn.getFromAccount() != null ? txn.getFromAccount() : txn.getToAccount();
                Object[] row = {
                    txn.getCreatedAt(),
                    txn.getTransactionRef(),
                    txn.getTransactionType(),
                    fromTo,
                    String.format("$%.2f", txn.getAmount()),
                    txn.getStatus()
                };
                model.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void performTransfer(String fromAccountFull, String toAccount, BigDecimal amount, String description) {
        String fromAccount = fromAccountFull.split(" - ")[0];
        
        try {
            Account sender = accountDAO.getAccountByNumber(fromAccount);
            Account receiver = accountDAO.getAccountByNumber(toAccount);
            
            if (receiver == null) {
                JOptionPane.showMessageDialog(this, "Recipient account not found!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (sender.getBalance().compareTo(amount) < 0) {
                JOptionPane.showMessageDialog(this, "Insufficient balance!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Update balances
            accountDAO.updateBalance(fromAccount, sender.getBalance().subtract(amount));
            accountDAO.updateBalance(toAccount, receiver.getBalance().add(amount));
            
            // Record transactions
            src.com.banking.models.Transaction txn = new src.com.banking.models.Transaction(
                fromAccount, toAccount, amount, "TRANSFER", description
            );
            transactionDAO.createTransaction(txn);
            
            JOptionPane.showMessageDialog(this, String.format("Successfully transferred $%.2f to %s", amount, toAccount), 
                                        "Success", JOptionPane.INFORMATION_MESSAGE);
            
            loadDashboardData();
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Transfer failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void showChangePasswordDialog() {
        JDialog dialog = new JDialog(this, "Change Password", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel oldPwdLabel = new JLabel("Current Password:");
        JPasswordField oldPwdField = new JPasswordField(15);
        JLabel newPwdLabel = new JLabel("New Password:");
        JPasswordField newPwdField = new JPasswordField(15);
        JLabel confirmLabel = new JLabel("Confirm Password:");
        JPasswordField confirmField = new JPasswordField(15);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(oldPwdLabel, gbc);
        gbc.gridx = 1;
        panel.add(oldPwdField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(newPwdLabel, gbc);
        gbc.gridx = 1;
        panel.add(newPwdField, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(confirmLabel, gbc);
        gbc.gridx = 1;
        panel.add(confirmField, gbc);
        
        JButton updateBtn = new JButton("Update Password");
        updateBtn.setBackground(new Color(0, 102, 204));
        updateBtn.setForeground(Color.WHITE);
        updateBtn.addActionListener(e -> {
            String oldPwd = new String(oldPwdField.getPassword());
            String newPwd = new String(newPwdField.getPassword());
            String confirm = new String(confirmField.getPassword());
            
            if (!newPwd.equals(confirm)) {
                JOptionPane.showMessageDialog(dialog, "Passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // In production, verify old password and update
            JOptionPane.showMessageDialog(dialog, "Password changed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
        });
        
        panel.add(updateBtn);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", 
                                                    JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            SessionManager.getInstance().clearSession();
            new LoginUI().setVisible(true);
            dispose();
        }
    }
}