package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.Account;
import service.PinHasher;

public class AccountDao {

    public Account login(String accountNumber, String pin)
            throws SQLException {

        String sql = "SELECT * FROM accounts WHERE account_number = ? AND pin_hash = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            ps.setString(2, PinHasher.sha256(pin));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Account(
                            rs.getInt("account_id"),
                            rs.getString("account_number"),
                            rs.getString("customer_name"),
                            rs.getBigDecimal("balance")
                    );
                }
            }
        }

        return null;
    }

    public Account findAccount(int accountId) throws SQLException {

        String sql = "SELECT * FROM accounts WHERE account_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, accountId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Account(
                            rs.getInt("account_id"),
                            rs.getString("account_number"),
                            rs.getString("customer_name"),
                            rs.getBigDecimal("balance")
                    );
                }
            }
        }

        return null;
    }
}
