
package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.BankTransaction;

public class TransactionDao {

    public void processTransaction(int accountId, String type,
                                   BigDecimal amount) throws SQLException {

        String select = "SELECT balance FROM accounts WHERE account_id = ? FOR UPDATE";

        String update = "UPDATE accounts SET balance = ? WHERE account_id = ?";

        String insert = "INSERT INTO transactions "
                + "(account_id, transaction_type, amount, balance_after) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                BigDecimal balance;

                try (PreparedStatement ps = con.prepareStatement(select)) {
                    ps.setInt(1, accountId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Account not found.");
                        }

                        balance = rs.getBigDecimal("balance");
                    }
                }

                BigDecimal newBalance;

                if ("DEPOSIT".equals(type)) {
                    newBalance = balance.add(amount);

                } else if ("WITHDRAWAL".equals(type)) {

                    if (balance.compareTo(amount) < 0) {
                        throw new SQLException("Insufficient balance.");
                    }

                    newBalance = balance.subtract(amount);

                } else {
                    throw new SQLException("Invalid transaction type.");
                }

                try (PreparedStatement ps = con.prepareStatement(update)) {
                    ps.setBigDecimal(1, newBalance);
                    ps.setInt(2, accountId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(insert)) {
                    ps.setInt(1, accountId);
                    ps.setString(2, type);
                    ps.setBigDecimal(3, amount);
                    ps.setBigDecimal(4, newBalance);
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public List<BankTransaction> getTransactions(int accountId)
            throws SQLException {

        List<BankTransaction> records = new ArrayList<>();

        String sql = "SELECT * FROM transactions "
                + "WHERE account_id = ? ORDER BY transaction_time DESC, transaction_id DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, accountId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    records.add(new BankTransaction(
                            rs.getInt("transaction_id"),
                            rs.getTimestamp("transaction_time"),
                            rs.getString("transaction_type"),
                            rs.getBigDecimal("amount"),
                            rs.getBigDecimal("balance_after")
                    ));
                }
            }
        }

        return records;
    }
}
