// AdminUI.java - Fixed with correct imports for your structure
package src.com.banking.ui;

import src.com.banking.dao.UserDAO;
import src.com.banking.dao.AccountDAO;
import src.com.banking.dao.TransactionDAO;
import src.com.banking.models.User;
import src.com.banking.models.Account;
import src.com.banking.models.Transaction;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class AdminUI extends JFrame {
    private UserDAO userDAO;
    private AccountDAO accountDAO;
    private TransactionDAO transactionDAO;
    private JTable userTable;
    private JTable transactionTable;
    private DefaultTableModel userModel;
    private DefaultTableModel transactionModel;
    
    public AdminUI() {
        userDAO = new UserDAO();
        accountDAO = new AccountDAO();
        transactionDAO = new TransactionDAO();
        initUI();
        loadData();
    }
    
    private void initUI() {
        setTitle("Admin Dashboard - Online Banking System");
        setSize(1400, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        setLayout(new BorderLayout());
        
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(0, 51, 102));
        headerPanel.setPreferredSize(new Dimension(0, 80));
        
        JLabel titleLabel = new JLabel("ADMIN CONTROL PANEL");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Tabbed Pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Users Tab
        tabbedPane.addTab("👥 Users Management", createUsersPanel());
        tabbedPane.addTab("💰 Transactions", createTransactionsPanel());
        tabbedPane.addTab("📊 Statistics", createStatisticsPanel());
        tabbedPane.addTab("⚙️ System Settings", createSettingsPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
        
        // Footer
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(new Color(240, 240, 240));
        footerPanel.setPreferredSize(new Dimension(0, 30));
        
        JLabel footerLabel = new JLabel("Admin Access Only - All actions are logged");
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        footerLabel.setForeground(Color.GRAY);
        footerPanel.add(footerLabel);
        
        add(footerPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadUsers());
        toolbar.add(refreshBtn);
        
        JButton addUserBtn = new JButton("Add User");
        addUserBtn.addActionListener(e -> showAddUserDialog());
        toolbar.add(addUserBtn);
        
        JButton deleteUserBtn = new JButton("Delete User");
        deleteUserBtn.addActionListener(e -> deleteSelectedUser());
        toolbar.add(deleteUserBtn);
        
        panel.add(toolbar, BorderLayout.NORTH);
        
        // Users Table
        String[] columns = {"User ID", "Username", "Full Name", "Email", "Phone", "Status", "Created Date"};
        userModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        userTable = new JTable(userModel);
        userTable.setFont(new Font("Arial", Font.PLAIN, 12));
        userTable.setRowHeight(25);
        userTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        userTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(userTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Filter:"));
        
        JComboBox<String> filterCombo = new JComboBox<>(new String[]{"All", "DEPOSIT", "WITHDRAWAL", "TRANSFER"});
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> {
            String filter = (String) filterCombo.getSelectedItem();
            loadTransactions(filter);
        });
        
        filterPanel.add(filterCombo);
        filterPanel.add(searchBtn);
        
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadTransactions("All"));
        filterPanel.add(refreshBtn);
        
        panel.add(filterPanel, BorderLayout.NORTH);
        
        // Transactions Table
        String[] columns = {"ID", "Reference", "From Account", "To Account", "Amount", "Type", "Status", "Date"};
        transactionModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        transactionTable = new JTable(transactionModel);
        transactionTable.setFont(new Font("Arial", Font.PLAIN, 12));
        transactionTable.setRowHeight(25);
        transactionTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        JScrollPane scrollPane = new JScrollPane(transactionTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        
        try {
            BigDecimal totalBalance = accountDAO.getTotalBankBalance();
            List<User> users = userDAO.getAllUsers();
            List<Account> accounts = accountDAO.getAllAccounts();
            List<Transaction> transactions = transactionDAO.getAllTransactions();
            
            // Stats Cards
            gbc.gridx = 0;
            gbc.gridy = 0;
            panel.add(createStatCard("Total Users", String.valueOf(users != null ? users.size() : 0), "👥", new Color(0, 102, 204)), gbc);
            
            gbc.gridx = 1;
            panel.add(createStatCard("Total Accounts", String.valueOf(accounts != null ? accounts.size() : 0), "💳", new Color(46, 204, 113)), gbc);
            
            gbc.gridx = 2;
            panel.add(createStatCard("Total Balance", String.format("$%.2f", totalBalance != null ? totalBalance : BigDecimal.ZERO), "💰", new Color(241, 196, 15)), gbc);
            
            gbc.gridx = 0;
            gbc.gridy = 1;
            panel.add(createStatCard("Transactions", String.valueOf(transactions != null ? transactions.size() : 0), "📊", new Color(155, 89, 182)), gbc);
            
            gbc.gridx = 1;
            double avgBalance = (accounts != null && accounts.size() > 0 && totalBalance != null) ? totalBalance.doubleValue() / accounts.size() : 0;
            panel.add(createStatCard("Average Balance", String.format("$%.2f", avgBalance), "📈", new Color(230, 126, 34)), gbc);
            
            gbc.gridx = 2;
            panel.add(createStatCard("Active Users", "Active", "✅", new Color(39, 174, 96)), gbc);
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading statistics: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        
        return panel;
    }
    
    private JPanel createStatCard(String title, String value, String icon, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));
        card.setPreferredSize(new Dimension(250, 150));
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 40));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 20));
        valueLabel.setForeground(color);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        card.add(iconLabel);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(valueLabel);
        
        return card;
    }
    
    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("System Settings"));
        formPanel.setPreferredSize(new Dimension(500, 400));
        
        GridBagConstraints formGbc = new GridBagConstraints();
        formGbc.insets = new Insets(10, 10, 10, 10);
        formGbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Interest Rate
        formGbc.gridx = 0;
        formGbc.gridy = 0;
        formPanel.add(new JLabel("Savings Interest Rate (%):"), formGbc);
        JTextField interestRateField = new JTextField("4.0", 10);
        formGbc.gridx = 1;
        formPanel.add(interestRateField, formGbc);
        
        // Minimum Balance
        formGbc.gridx = 0;
        formGbc.gridy = 1;
        formPanel.add(new JLabel("Minimum Balance Required:"), formGbc);
        JTextField minBalanceField = new JTextField("500", 10);
        formGbc.gridx = 1;
        formPanel.add(minBalanceField, formGbc);
        
        // Transaction Limit
        formGbc.gridx = 0;
        formGbc.gridy = 2;
        formPanel.add(new JLabel("Daily Transaction Limit:"), formGbc);
        JTextField txLimitField = new JTextField("50000", 10);
        formGbc.gridx = 1;
        formPanel.add(txLimitField, formGbc);
        
        // Save Button
        JButton saveBtn = new JButton("Save Settings");
        saveBtn.setBackground(new Color(0, 102, 204));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("Arial", Font.BOLD, 14));
        saveBtn.addActionListener(e -> {
            // Save settings logic here
            JOptionPane.showMessageDialog(panel, "Settings saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        });
        
        formGbc.gridx = 0;
        formGbc.gridy = 3;
        formGbc.gridwidth = 2;
        formPanel.add(saveBtn, formGbc);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(formPanel, gbc);
        
        return panel;
    }
    
    private void loadData() {
        loadUsers();
        loadTransactions("All");
    }
    
    private void loadUsers() {
        try {
            List<User> users = userDAO.getAllUsers();
            userModel.setRowCount(0);
            
            if (users != null) {
                for (User user : users) {
                    Object[] row = {
                        user.getUserId(),
                        user.getUsername(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getPhone(),
                        user.isActive() ? "Active" : "Inactive",
                        user.getCreatedAt()
                    };
                    userModel.addRow(row);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading users: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadTransactions(String filter) {
        try {
            List<Transaction> transactions = transactionDAO.getAllTransactions();
            transactionModel.setRowCount(0);
            
            if (transactions != null) {
                for (Transaction txn : transactions) {
                    if (!filter.equals("All") && !txn.getTransactionType().equals(filter)) {
                        continue;
                    }
                    
                    Object[] row = {
                        txn.getTransactionId(),
                        txn.getTransactionRef(),
                        txn.getFromAccount() != null ? txn.getFromAccount() : "N/A",
                        txn.getToAccount() != null ? txn.getToAccount() : "N/A",
                        String.format("$%.2f", txn.getAmount()),
                        txn.getTransactionType(),
                        txn.getStatus(),
                        txn.getCreatedAt()
                    };
                    transactionModel.addRow(row);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading transactions: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showAddUserDialog() {
        JDialog dialog = new JDialog(this, "Add New User", true);
        dialog.setSize(450, 550);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JTextField usernameField = new JTextField(15);
        JTextField fullNameField = new JTextField(15);
        JTextField emailField = new JTextField(15);
        JTextField phoneField = new JTextField(15);
        JPasswordField passwordField = new JPasswordField(15);
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"USER", "ADMIN"});
        
        int row = 0;
        addFormField(panel, gbc, "Username:", usernameField, row++);
        addFormField(panel, gbc, "Full Name:", fullNameField, row++);
        addFormField(panel, gbc, "Email:", emailField, row++);
        addFormField(panel, gbc, "Phone:", phoneField, row++);
        addFormField(panel, gbc, "Password:", passwordField, row++);
        addFormField(panel, gbc, "Role:", roleCombo, row++);
        
        JButton createBtn = new JButton("Create User");
        createBtn.setBackground(new Color(0, 102, 204));
        createBtn.setForeground(Color.WHITE);
        createBtn.addActionListener(e -> {
            // In production, save to database
            JOptionPane.showMessageDialog(dialog, "User created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
            loadUsers();
        });
        
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(createBtn, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void addFormField(JPanel panel, GridBagConstraints gbc, String label, JComponent field, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }
    
    private void deleteSelectedUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this user?", "Confirm", 
                                                    JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            // In production, delete from database
            userModel.removeRow(selectedRow);
            JOptionPane.showMessageDialog(this, "User deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}