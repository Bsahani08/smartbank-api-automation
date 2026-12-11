
package com.smartbank.qa.steps;

import com.smartbank.qa.database.TransactionRepository;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class PaymentSteps {

    private Response response;

    // Verify API is running
    @Given("the SmartBank payment API is running")
    public void paymentApiIsRunning() {
        assertEquals(true, CucumberHooks.mockServer.isRunning());
    }

    // Submit authenticated payment
    @When("I submit a payment with amount {int} and valid authentication")
    public void submitValidAuthenticatedPayment(int amount) {

        response = RestAssured.given()
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer test-token")
                .body("""
                {
                    "accountNumber": "1234567890",
                    "beneficiaryAccount": "9876543210",
                    "amount": %d,
                    "currency": "INR"
                }
                """.formatted(amount))
                .when()
                .post("/api/payments");

        // Save successful API payment in H2 database
        if (response.getStatusCode() == 201) {

            TransactionRepository repository =
                    new TransactionRepository();

            repository.saveTransaction(
                    response.jsonPath().getString("paymentId"),
                    "1234567890",
                    "9876543210",
                    new BigDecimal(amount),
                    "INR",
                    response.jsonPath().getString("status")
            );
        }
    }

    // Submit duplicate payment
    @When("I submit a payment with amount {int} and duplicate reference {string}")
    public void submitDuplicatePayment(int amount, String reference) {

        response = RestAssured.given()
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer test-token")
                .header("Idempotency-Key", reference)
                .body("""
                {
                    "amount": %d,
                    "currency": "INR"
                }
                """.formatted(amount))
                .when()
                .post("/api/payments");
    }

    // Submit payment without authentication
    @When("I submit a payment with amount {int} without authentication")
    public void submitUnauthenticatedPayment(int amount) {

        response = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("""
                {
                    "amount": %d,
                    "currency": "INR"
                }
                """.formatted(amount))
                .when()
                .post("/api/payments");
    }

    // Verify API response status
    @Then("the payment response status should be {int}")
    public void verifyResponseStatus(int expectedStatus) {

        assertEquals(expectedStatus, response.getStatusCode());
    }

    // Verify payment status
    @Then("the payment status should be {string}")
    public void verifyPaymentStatus(String expectedStatus) {

        assertEquals(
                expectedStatus,
                response.jsonPath().getString("status")
        );
    }

    // Verify rejection message
    @Then("the rejection message should be {string}")
    public void verifyRejectionMessage(String expectedMessage) {

        assertEquals(
                expectedMessage,
                response.jsonPath().getString("message")
        );
    }

    // Verify successful payment is stored in database
    @Then("the payment should be stored in the database")
    public void verifyPaymentStoredInDatabase() {

        TransactionRepository repository =
                new TransactionRepository();

        assertEquals(1,
                repository.getTransactionCount("PAY1001"));

        assertEquals("SUCCESS",
                repository.getTransactionStatus("PAY1001"));

        System.out.println("Payment successfully verified in database!");
    }

    // Verify rejected payment is not stored
    @Then("the rejected payment should not be stored in the database")
    public void verifyRejectedPaymentNotStored() {

        TransactionRepository repository =
                new TransactionRepository();

        assertEquals(0,
                repository.getTotalTransactionCount());

        System.out.println("Rejected payment not found in database!");
    }

    // Submit payment without account number
@When("I submit a payment without account number")
public void submitPaymentWithoutAccountNumber() {

    response = RestAssured.given()
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer test-token")
            .body("""
            {
                "beneficiaryAccount": "9876543210",
                "amount": 5000,
                "currency": "INR"
            }
            """)
            .when()
            .post("/api/payments");
}
// Verify payment ID is not empty
@Then("the payment ID should not be empty")
public void verifyPaymentIdNotEmpty() {

    String paymentId = response.jsonPath().getString("paymentId");

    assertNotNull("Payment ID should not be null", paymentId);
    assertFalse("Payment ID should not be empty", paymentId.trim().isEmpty());

    System.out.println("Payment ID validation passed: " + paymentId);
}

// Verify payment ID format
@Then("the payment ID should start with PAY")
public void verifyPaymentIdFormat() {

    String paymentId = response.jsonPath().getString("paymentId");

    assertNotNull("Payment ID should not be null", paymentId);
    assertTrue("Payment ID should start with PAY", paymentId.startsWith("PAY"));

    System.out.println("Payment ID format validation passed!");
}

// Verify JSON response content type
@Then("the response content type should be JSON")
public void verifyResponseContentType() {

    String contentType = response.getContentType();

    assertTrue(
            "Response should have JSON content type",
            contentType != null && contentType.toLowerCase().contains("application/json")
    );

    System.out.println("JSON content type validation passed!");
}
}
