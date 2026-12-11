
package com.smartbank.qa.database;

import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;

public class DatabaseTest {

    private TransactionRepository repository;

    @Before
    public void setup() {
        DatabaseManager.createTransactionsTable();
        repository = new TransactionRepository();
    }

    @Test
    public void shouldSaveAndRetrieveSuccessfulPayment() {

        repository.saveTransaction(
                "PAY1001",
                "1234567890",
                "9876543210",
                new BigDecimal("5000.00"),
                "INR",
                "SUCCESS"
        );

        int count = repository.getTransactionCount("PAY1001");

        String status = repository.getTransactionStatus("PAY1001");

        assertEquals(1, count);
        assertEquals("SUCCESS", status);

        System.out.println("SQL transaction validation passed!");
        System.out.println("Payment ID: PAY1001");
        System.out.println("Payment Status: " + status);
    }

    @Test
    public void shouldReturnZeroForNonExistingPayment() {

        assertEquals(0,
                repository.getTransactionCount("INVALID_PAYMENT"));
    }
}
