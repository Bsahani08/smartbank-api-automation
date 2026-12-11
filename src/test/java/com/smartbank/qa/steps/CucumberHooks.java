
package com.smartbank.qa.steps;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.smartbank.qa.database.DatabaseManager;
import com.smartbank.qa.database.TransactionRepository;

import io.restassured.RestAssured;
import io.cucumber.java.After;
import io.cucumber.java.Before;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

public class CucumberHooks {

    public static WireMockServer mockServer;

    @Before
    public void startServer() {

        // Initialize database
        DatabaseManager.createTransactionsTable();

        // Clear previous scenario transactions
        TransactionRepository repository = new TransactionRepository();
        repository.deleteAllTransactions();

        // Start mock banking API
        mockServer = new WireMockServer(8089);
        mockServer.start();

        RestAssured.baseURI = "http://localhost:8089";

        // Successful payment
        mockServer.stubFor(post(urlEqualTo("/api/payments"))
                .withRequestBody(matchingJsonPath("$.amount", matching("5000|99999|100000")))
                .willReturn(aResponse()
                        .withStatus(201)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                        {"paymentId":"PAY1001","status":"SUCCESS"}
                        """)));

       // Transaction limit rejection
mockServer.stubFor(post(urlEqualTo("/api/payments"))
        .withRequestBody(matchingJsonPath("$.amount", matching("100001|200000")))
        .willReturn(aResponse()
                .withStatus(400)
                .withHeader("Content-Type", "application/json")
                .withBody("""
                {"status":"REJECTED","message":"Transaction limit exceeded"}
                """)));

        // Duplicate payment - highest priority
mockServer.stubFor(post(urlEqualTo("/api/payments"))
        .atPriority(1)
        .withHeader("Idempotency-Key", equalTo("DUPLICATE001"))
        .willReturn(aResponse()
                .withStatus(409)
                .withHeader("Content-Type", "application/json")
                .withBody("""
                {"status":"REJECTED","message":"Duplicate payment"}
                """)));

        // Zero payment amount
mockServer.stubFor(post(urlEqualTo("/api/payments"))
        .withRequestBody(matchingJsonPath("$.amount", equalTo("0")))
        .willReturn(aResponse()
                .withStatus(400)
                .withHeader("Content-Type", "application/json")
                .withBody("""
                {"status":"REJECTED","message":"Invalid payment amount"}
                """)));

// Negative payment amount
mockServer.stubFor(post(urlEqualTo("/api/payments"))
        .withRequestBody(matchingJsonPath("$.amount", equalTo("-500")))
        .willReturn(aResponse()
                .withStatus(400)
                .withHeader("Content-Type", "application/json")
                .withBody("""
                {"status":"REJECTED","message":"Invalid payment amount"}
                """))); 
               
        // Missing account number
mockServer.stubFor(post(urlEqualTo("/api/payments"))
        .atPriority(2)
        .withRequestBody(matchingJsonPath("$.amount", equalTo("5000")))
        .withRequestBody(notMatching(".*accountNumber.*"))
        .willReturn(aResponse()
                .withStatus(400)
                .withHeader("Content-Type", "application/json")
                .withBody("""
                {"status":"REJECTED","message":"Account number is required"}
                """)));                    

        // Unauthorized payment
        mockServer.stubFor(post(urlEqualTo("/api/payments"))
                .atPriority(1)
                .withHeader("Authorization", absent())
                .willReturn(aResponse()
                        .withStatus(401)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                        {"status":"UNAUTHORIZED","message":"Authentication required"}
                        """)));
    }

    @After
    public void stopServer() {

        if (mockServer != null && mockServer.isRunning()) {
            mockServer.stop();
        }
    }
}
