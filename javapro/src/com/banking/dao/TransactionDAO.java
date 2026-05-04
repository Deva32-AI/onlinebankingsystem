// src/com/banking/dao/TransactionDAO.java
package src.com.banking.dao;

import src.com.banking.database.DatabaseConnection;
import src.com.banking.models.Transaction;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {
    
    public boolean createTransaction(Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions (transaction_ref, from_account, to_account, amount, transaction_type, description) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, transaction.getTransactionRef());
            pstmt.setString(2, transaction.getFromAccount());
            pstmt.setString(3, transaction.getToAccount());
            pstmt.setBigDecimal(4, transaction.getAmount());
            pstmt.setString(5, transaction.getTransactionType());
            pstmt.setString(6, transaction.getDescription());
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    public List<Transaction> getTransactionsByAccount(String accountNumber, int limit) throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE from_account = ? OR to_account = ? ORDER BY created_at DESC LIMIT ?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, accountNumber);
            pstmt.setString(2, accountNumber);
            pstmt.setInt(3, limit);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                transactions.add(extractTransaction(rs));
            }
        }
        return transactions;
    }
    
    public List<Transaction> getAllTransactions() throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions ORDER BY created_at DESC LIMIT 100";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                transactions.add(extractTransaction(rs));
            }
        }
        return transactions;
    }
    
    private Transaction extractTransaction(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(rs.getInt("transaction_id"));
        transaction.setTransactionRef(rs.getString("transaction_ref"));
        transaction.setFromAccount(rs.getString("from_account"));
        transaction.setToAccount(rs.getString("to_account"));
        transaction.setAmount(rs.getBigDecimal("amount"));
        transaction.setTransactionType(rs.getString("transaction_type"));
        transaction.setStatus(rs.getString("status"));
        transaction.setDescription(rs.getString("description"));
        transaction.setCreatedAt(rs.getString("created_at"));
        return transaction;
    }
}