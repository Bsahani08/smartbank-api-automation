
package com.smartbank.qa.database;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TransactionRepository {

    // 1. Save transaction into database
    public void saveTransaction(
            String paymentId,
            String accountNumber,
            String beneficiaryAccount,
            BigDecimal amount,
            String currency,
            String status) {

        String sql = """
                INSERT INTO transactions
                (payment_id, account_number, beneficiary_account,
                 amount, currency, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, paymentId);
            statement.setString(2, accountNumber);
            statement.setString(3, beneficiaryAccount);
            statement.setBigDecimal(4, amount);
            statement.setString(5, currency);
            statement.setString(6, status);

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save transaction", e);
        }
    }

    // 2. Get transaction count by payment ID
    public int getTransactionCount(String paymentId) {

        String sql = """
                SELECT COUNT(*) FROM transactions
                WHERE payment_id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, paymentId);

            ResultSet result = statement.executeQuery();

            if (result.next()) {
                return result.getInt(1);
            }

            return 0;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to retrieve transaction", e);
        }
    }

    // 3. Get transaction status by payment ID
    public String getTransactionStatus(String paymentId) {

        String sql = """
                SELECT status FROM transactions
                WHERE payment_id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, paymentId);

            ResultSet result = statement.executeQuery();

            if (result.next()) {
                return result.getString("status");
            }

            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to retrieve status", e);
        }
    }

    // 4. Delete all transactions
    public void deleteAllTransactions() {

        String sql = "DELETE FROM transactions";

        try (Connection connection = DatabaseManager.getConnection();
             java.sql.Statement statement = connection.createStatement()) {

            statement.executeUpdate(sql);

        } catch (SQLException e) {
            throw new RuntimeException("Failed to clear transactions", e);
        }
    }

    // 5. Get total number of transactions
    public int getTotalTransactionCount() {

        String sql = "SELECT COUNT(*) FROM transactions";

        try (Connection connection = DatabaseManager.getConnection();
             java.sql.Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            result.next();
            return result.getInt(1);

        } catch (SQLException e) {
            throw new RuntimeException("Failed to count transactions", e);
        }
    }
}
