
Feature: SmartBank Payment API Risk Controls

  Background:
    Given the SmartBank payment API is running

   @positive
  Scenario: Process a valid domestic payment
    When I submit a payment with amount 5000 and valid authentication
    Then the payment response status should be 201
    And the payment status should be "SUCCESS"
    And the payment ID should not be empty
    And the payment ID should start with PAY
    And the response content type should be JSON

  @risk-control
  Scenario: Reject a payment exceeding the transaction limit
    When I submit a payment with amount 200000 and valid authentication
    Then the payment response status should be 400
    And the rejection message should be "Transaction limit exceeded"

  @duplicate
  Scenario: Reject a duplicate payment
    When I submit a payment with amount 5000 and duplicate reference "DUPLICATE001"
    Then the payment response status should be 409
    And the rejection message should be "Duplicate payment"

  @security
  Scenario: Reject a payment without authentication
    When I submit a payment with amount 5000 without authentication
    Then the payment response status should be 401
    And the payment status should be "UNAUTHORIZED"

  @negative @datadriven
  Scenario Outline: Validate payment amount
    When I submit a payment with amount <amount> and valid authentication
    Then the payment response status should be <statusCode>
    And the payment status should be "<paymentStatus>"
    And the rejection message should be "<message>"
    And the rejected payment should not be stored in the database

    Examples:
      | amount | statusCode | paymentStatus | message                     |
      | 0      | 400        | REJECTED      | Invalid payment amount      |
      | -500   | 400        | REJECTED      | Invalid payment amount      |
      | 100001 | 400        | REJECTED      | Transaction limit exceeded  |

  @negative
  Scenario: Reject a payment with missing account number
    When I submit a payment without account number
    Then the payment response status should be 400
    And the rejection message should be "Account number is required"
    And the rejected payment should not be stored in the database

  @boundary
  Scenario Outline: Validate payment transaction limit boundary
    When I submit a payment with amount <amount> and valid authentication
    Then the payment response status should be <statusCode>

    Examples:
      | amount | statusCode |
      | 99999  | 201        |
      | 100000 | 201        |
      | 100001 | 400        |
