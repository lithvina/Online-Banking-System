package bank;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;

public class TransactionDAO {

    public void addTransaction(Integer fromAccount, Integer toAccount, double amount, String type) throws SQLException {
        String sql = "INSERT INTO transactions (from_account, to_account, amount, transaction_type, transaction_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (fromAccount == null) pstmt.setNull(1, java.sql.Types.INTEGER);
            else pstmt.setInt(1, fromAccount);

            if (toAccount == null) pstmt.setNull(2, java.sql.Types.INTEGER);
            else pstmt.setInt(2, toAccount);

            pstmt.setDouble(3, amount);
            pstmt.setString(4, type);
            pstmt.setTimestamp(5, new Timestamp(System.currentTimeMillis()));

            pstmt.executeUpdate();
            System.out.println("Transaction recorded: " + type + " of amount " + amount);
        }
    }
}
