// src/com/banking/ui/RegisterUI.java
package src.com.banking.ui;

import src.com.banking.dao.UserDAO;
import src.com.banking.dao.AccountDAO;
import src.com.banking.models.User;
import src.com.banking.models.Account;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;

public class RegisterUI extends JFrame {
    private JTextField usernameField, fullNameField, emailField, phoneField;
    private JPasswordField passwordField;
    private JTextArea addressArea;
    private UserDAO userDAO;
    private AccountDAO accountDAO;
    
    public RegisterUI() {
        userDAO = new UserDAO();
        accountDAO = new AccountDAO();
        initUI();
    }
    
    private void initUI() {
        setTitle("Online Banking System - Register");
        setSize(500, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        // Title
        JLabel titleLabel = new JLabel("Create New Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(new Color(0, 51, 102));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Username
        addFormField(formPanel, gbc, "Username:", usernameField = new JTextField(20), 0);
        // Full Name
        addFormField(formPanel, gbc, "Full Name:", fullNameField = new JTextField(20), 1);
        // Email
        addFormField(formPanel, gbc, "Email:", emailField = new JTextField(20), 2);
        // Phone
        addFormField(formPanel, gbc, "Phone:", phoneField = new JTextField(20), 3);
        // Password
        addFormField(formPanel, gbc, "Password:", passwordField = new JPasswordField(20), 4);
        // Address
        JLabel addressLabel = new JLabel("Address:");
        addressLabel.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(addressLabel, gbc);
        
        addressArea = new JTextArea(3, 20);
        addressArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(addressArea);
        gbc.gridx = 1;
        gbc.gridy = 5;
        formPanel.add(scrollPane, gbc);
        
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton registerButton = new JButton("Register");
        registerButton.setBackground(new Color(0, 102, 204));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("Arial", Font.BOLD, 14));
        registerButton.setPreferredSize(new Dimension(120, 40));
        registerButton.addActionListener(e -> registerUser());
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setBackground(Color.GRAY);
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFont(new Font("Arial", Font.BOLD, 14));
        cancelButton.setPreferredSize(new Dimension(120, 40));
        cancelButton.addActionListener(e -> {
            new LoginUI().setVisible(true);
            dispose();
        });
        
        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void addFormField(JPanel panel, GridBagConstraints gbc, String labelText, JComponent field, int row) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(label, gbc);
        
        field.setFont(new Font("Arial", Font.PLAIN, 12));
        gbc.gridx = 1;
        gbc.gridy = row;
        panel.add(field, gbc);
    }
    
    private void registerUser() {
        String username = usernameField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());
        String address = addressArea.getText().trim();
        
        // Validation
        if (username.isEmpty() || fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            User user = new User();
            user.setUsername(username);
            user.setPasswordHash(password); // In production, hash this
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPhone(phone);
            user.setAddress(address);
            user.setRole("USER");
            
            if (userDAO.createUser(user)) {
                // Create default savings account
                Account account = new Account(null, user.getUserId(), "SAVINGS", new BigDecimal("1000.00"));
                accountDAO.createAccount(account);
                
                JOptionPane.showMessageDialog(this, "Registration Successful!\nYour Account Number: " + account.getAccountNumber() + "\nInitial Balance: $1,000.00", "Success", JOptionPane.INFORMATION_MESSAGE);
                
                new LoginUI().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}
