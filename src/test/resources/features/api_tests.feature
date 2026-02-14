@api
Feature: API Tests

  Background:
    Given the base URL is "https://automation-backend-ec08fe65847a.herokuapp.com/api/v1"

  @case1
  Scenario: Case1 - Login with invalid credentials
    When I send a POST request to "/auth/login" with payload:
      """
      {
        "email": "admin@gmail.com",
        "password": "123456"
      }
      """
    Then the response should contain message "Invalid credentials"

  @case2
  Scenario: Case2 - Create agency without authentication
    When I send a POST request to "/agencies/add" with payload:
      """
      {
        "name": "Rehan",
        "address": "some value",
        "phone": "1234567890",
        "email": "rehan@test.com"
      }
      """
    Then the response should contain message "Please authenticate"

  @case3
  Scenario: Case3 - Login, Create Agency, and Verify GetById
    When I send a POST request to "/auth/login" with payload:
      """
      {
        "email": "admin@gmail.com",
        "password": "admin@123"
      }
      """
    Then the response status code should be 200
    And I extract and store the access token from response

    When I send an authenticated POST request to "/agencies/add" with unique agency data:
      | name    | Rehan      |
      | address | some value |
      | phone   | 1234567890 |
    Then the response status code should be 200
    And I extract and store the agency id from response

    When I send an authenticated GET request to "/agencies/{id}" using stored id
    Then the response status code should be 200
    And the agency response should match the created agency data
