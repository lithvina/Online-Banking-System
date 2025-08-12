package bank;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public void createAccount(String holderName, double initialBalance) throws SQLException {
        String sql = "INSERT INTO accounts (account_holder, balance) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, holderName);
            pstmt.setDouble(2, initialBalance);
            pstmt.executeUpdate();
            System.out.println("Account created for " + holderName);
        }
    }

    public Account getAccountById(int accountId) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE account_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, accountId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Account(rs.getInt("account_id"), rs.getString("account_holder"), rs.getDouble("balance"));
            }
        }
        return null;
    }

    public List<Account> getAllAccounts() throws SQLException {
        String sql = "SELECT * FROM accounts";
        List<Account> accounts = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                accounts.add(new Account(rs.getInt("account_id"), rs.getString("account_holder"), rs.getDouble("balance")));
            }
        }
        return accounts;
    }

    public void updateBalance(int accountId, double newBalance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, newBalance);
            pstmt.setInt(2, accountId);
            pstmt.executeUpdate();
        }
    }
}
