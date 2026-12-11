
package com.smartbank.qa.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String URL =
            "jdbc:h2:mem:smartbankdb;DB_CLOSE_DELAY=-1";

    private static final String USER = "sa";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void createTransactionsTable() {

        String sql = """
                CREATE TABLE IF NOT EXISTS transactions (
                    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
                    payment_id VARCHAR(50),
                    account_number VARCHAR(20),
                    beneficiary_account VARCHAR(20),
                    amount DECIMAL(15,2),
                    currency VARCHAR(3),
                    status VARCHAR(20)
                )
                """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(sql);
            System.out.println("Transactions table created successfully.");

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to create transactions table", e);
        }
    }
}
