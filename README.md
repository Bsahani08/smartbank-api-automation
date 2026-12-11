# SmartBank – Banking API Testing Project

## About

SmartBank is a small QA Automation project that I built to practise API testing using Java.

I wanted to work on a project where I could test different payment scenarios, understand how APIs respond to valid and invalid requests, and learn how to automate these checks.

I created a simulated banking payment API and wrote automated test cases for different situations, such as successful payments, duplicate transactions, invalid amounts and authentication failures.

I also added database checks to verify transaction records and configured a basic GitHub Actions workflow for automated test execution.

## Technologies Used

- Java 17
- Rest Assured
- Cucumber
- JUnit
- Maven
- WireMock
- H2 Database
- JDBC and SQL
- GitHub Actions

## What I Worked On

While building this project, I covered the following scenarios:

- Checking whether a payment is processed successfully.
- Rejecting payments above the allowed transaction limit.
- Checking duplicate payment requests.
- Testing payment requests without authentication.
- Validating zero and negative payment amounts.
- Checking requests with a missing account number.
- Testing payment amounts around the transaction limit.
- Checking payment IDs and API response content type.
- Verifying transaction records in the database.

## Project Structure

```text
SmartBank/
├── .github/
│   └── workflows/
│       └── ci.yml
├── src/
│   └── test/
│       ├── java/com/smartbank/qa/
│       │   ├── database/
│       │   ├── runner/
│       │   └── steps/
│       └── resources/
│           └── features/
├── pom.xml
└── README.md
```

## How to Run

Make sure Java 17 and Maven are installed on your system.

Clone the repository, open the project folder in your terminal and run:

```bash
mvn clean test -Dtest=TestRunner
```

## Test Results

In my latest local execution, all 11 scenarios passed successfully.

- Total scenarios: 11
- Passed: 11
- Failed: 0

## Test Reports

Cucumber generates HTML and JSON reports after running the tests.

You can find them here:

```text
target/cucumber-reports/
```

Open `cucumber.html` in your browser to see the test results.

## GitHub Actions

I have added a GitHub Actions workflow to run the test suite automatically when code is pushed or a pull request is created against the `main` branch.

The workflow also uploads the Cucumber reports as an artifact.

## A Small Note

This project uses WireMock to simulate the banking payment API. It is not connected to a real banking application.

H2 is used as an in-memory database. The test code saves successful mocked payment responses into the database so that database validation can also be performed.

## What I Learned

Working on SmartBank gave me practical experience with Java-based API automation, writing Cucumber scenarios, validating API responses, checking database records and setting up a basic CI workflow.

It also helped me understand how positive, negative and boundary test cases are used when testing payment-related functionality.