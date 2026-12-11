# SmartBank – Banking API Test Automation Framework

A hands-on API testing project where I built and tested automated scenarios for common banking payment workflows. The main goal was to check how a payment API responds to valid requests, invalid inputs, authentication issues, duplicate transactions, and transaction-limit conditions.

I used Java, Rest Assured, Cucumber, and Maven to build the framework, with WireMock to simulate the API responses. I also added database validation using H2 and configured GitHub Actions to run the tests automatically.

## Project Overview

- **Project:** SmartBank – Banking API Test Automation
- **Testing approach:** API Testing, BDD, Data-Driven Testing, Boundary-Value Testing
- **Language:** Java 17
- **Build tool:** Maven
- **Test execution:** JUnit and Cucumber
- **CI:** GitHub Actions

## Test Execution Report

I created a custom HTML report using the actual Cucumber JSON execution results. It includes an execution summary, pass/fail counts, feature-wise breakdown, scenario details, step-level results, and execution durations.

**[View SmartBank Custom QA Execution Report](reports/smartbank-test-report.html)**

The report is generated locally from the test results. The copy in the `reports/` folder is included in this repository so it can be viewed directly on GitHub.

## What I Tested

The framework currently covers 11 banking payment scenarios:

| Test scenario | Expected behaviour |
|---|---|
| Valid domestic payment | Payment accepted |
| Transaction above the limit | Request rejected |
| Duplicate payment | Duplicate request rejected |
| Missing authentication | Unauthorized response |
| Zero payment amount | Invalid request rejected |
| Negative payment amount | Invalid request rejected |
| Amount above the permitted limit | Invalid request rejected |
| Missing account number | Invalid request rejected |
| Amount just below the limit | Payment accepted |
| Amount at the transaction limit | Payment accepted |
| Amount just above the limit | Payment rejected |

The scenarios validate HTTP response codes, response data, payment IDs, and relevant error conditions.

## Tech Stack

| Technology | How I used it |
|---|---|
| Java 17 | Test automation implementation |
| Rest Assured | Sending API requests and validating responses |
| Cucumber / Gherkin | Writing readable BDD test scenarios |
| JUnit | Test execution |
| Maven | Dependency and build management |
| WireMock | Simulating banking API responses |
| H2 Database | In-memory database validation |
| JDBC / SQL | Working with test transaction records |
| GitHub Actions | Automated CI test execution |

## How the Framework Works

1. Cucumber reads the scenarios written in Gherkin.
2. Step definitions execute the corresponding API test actions.
3. Rest Assured sends requests to the simulated payment API.
4. WireMock returns configured API responses.
5. The framework checks response status codes and response content.
6. H2 and JDBC are used for test transaction-record validation.
7. Cucumber produces HTML and JSON execution reports.
8. A custom Node.js script reads the JSON results and generates a detailed HTML report.

## Project Structure

```text
SmartBank/
│
├── .github/
│   └── workflows/
│       └── ci.yml
│
├── reports/
│   └── smartbank-test-report.html
│
├── scripts/
│   └── generate-report.js
│
├── src/
│   └── test/
│       ├── java/
│       │   └── com/smartbank/qa/
│       │       ├── database/
│       │       │   ├── DatabaseManager.java
│       │       │   ├── DatabaseTest.java
│       │       │   └── TransactionRepository.java
│       │       │
│       │       ├── steps/
│       │       │   ├── CucumberHooks.java
│       │       │   └── PaymentSteps.java
│       │       │
│       │       └── runner/
│       │           └── TestRunner.java
│       │
│       └── resources/
│           └── features/
│               └── payment.feature
│
├── pom.xml
├── README.md
└── .gitignore
```

## Run the Tests Locally

**Prerequisites**

- Java 17
- Maven
- Node.js (for generating the custom HTML report)

Clone the repository:

```bash
git clone https://github.com/Bsahani08/smartbank-api-automation.git
cd smartbank-api-automation
```

Run the Cucumber tests:

```bash
mvn clean test -Dtest=TestRunner
```

Generate the custom HTML report:

```bash
node scripts/generate-report.js
```

Open the generated report:

```bash
open target/cucumber-reports/smartbank-test-report.html
```

To update the report included in the repository after a new test run:

```bash
mkdir -p reports
cp target/cucumber-reports/smartbank-test-report.html reports/
```

## Continuous Integration

I configured a GitHub Actions workflow to run the automated tests when changes are pushed to the repository.

**[View GitHub Actions and CI Results](https://github.com/Bsahani08/smartbank-api-automation/actions)**

The workflow uses Maven to execute the test suite and provides an automated check of the project build.

![GitHub Actions](https://github.com/Bsahani08/smartbank-api-automation/actions/workflows/ci.yml/badge.svg?branch=main)

## A Few Things I Learned

Building this project helped me get more practical experience with API automation and the testing process.

- Writing test scenarios in Gherkin and connecting them to Java step definitions.
- Validating API responses using Rest Assured.
- Testing negative cases and transaction boundary conditions.
- Simulating API behaviour using WireMock.
- Performing database checks with JDBC and SQL.
- Generating readable test execution reports.
- Running automated tests through a GitHub Actions pipeline.

## Important Note

This is a test automation framework built around a **simulated banking payment API**. WireMock is used to mock API responses, and H2 is used as an in-memory test database. It does not connect to a real banking system or process actual financial transactions.

## Repository

**GitHub:** https://github.com/Bsahani08/smartbank-api-automation

Thanks for checking out my project!
