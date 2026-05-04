// src/com/banking/ui/TransactionHistoryUI.java
package src.com.banking.ui;

import src.com.banking.dao.TransactionDAO;
import src.com.banking.models.Transaction;
import src.com.banking.utils.SessionManager;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class TransactionHistoryUI extends JFrame {
    private TransactionDAO transactionDAO;
    private JTable transactionTable;
    private DefaultTableModel tableModel;
    
    public TransactionHistoryUI(String accountNumber) {
        transactionDAO = new TransactionDAO();
        initUI(accountNumber);
        loadTransactions(accountNumber);
    }
    
    private void initUI(String accountNumber) {
        setTitle("Transaction History - Account: " + accountNumber);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Title
        JLabel titleLabel = new JLabel("Transaction History");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"Date", "Reference", "Type", "From/To", "Amount", "Status", "Description"};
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
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Export Button
        JButton exportBtn = new JButton("Export to CSV");
        exportBtn.setBackground(new Color(0, 102, 204));
        exportBtn.setForeground(Color.WHITE);
        exportBtn.addActionListener(e -> exportToCSV());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(exportBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadTransactions(String accountNumber) {
        try {
            List<Transaction> transactions = transactionDAO.getTransactionsByAccount(accountNumber, 100);
            tableModel.setRowCount(0);
            
            for (Transaction txn : transactions) {
                String fromTo = "";
                if (txn.getTransactionType().equals("TRANSFER")) {
                    if (txn.getFromAccount() != null && txn.getFromAccount().equals(accountNumber)) {
                        fromTo = "To: " + txn.getToAccount();
                    } else {
                        fromTo = "From: " + txn.getFromAccount();
                    }
                } else if (txn.getTransactionType().equals("DEPOSIT")) {
                    fromTo = "Self Deposit";
                } else if (txn.getTransactionType().equals("WITHDRAWAL")) {
                    fromTo = "Self Withdrawal";
                }
                
                Object[] row = {
                    txn.getCreatedAt(),
                    txn.getTransactionRef(),
                    txn.getTransactionType(),
                    fromTo,
                    String.format("$%.2f", txn.getAmount()),
                    txn.getStatus(),
                    txn.getDescription()
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void exportToCSV() {
        try {
            // In production, write to file
            JOptionPane.showMessageDialog(this, "Export feature will be implemented soon!", "Info", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}