Feature: Convert Java objects to and from JSON
  As a developer building a web service
  I want to convert Java objects to JSON and parse JSON back into objects
  So that my service can exchange data with other systems

  Scenario: Serialize an object to JSON
    Given a user named "Ann" with nickname "annie" aged 30
    When I convert the user to JSON
    Then the JSON should be:
      """
      {"name":"Ann","nickname":"annie","age":30}
      """

  Scenario: Parse valid JSON into an object
    Given the JSON text:
      """
      {"name":"Ann","nickname":"annie","age":30}
      """
    When I parse the JSON into a user
    Then the user should be named "Ann" with age 30

  Scenario: Reject malformed JSON
    Given the JSON text:
      """
      {"name":
      """
    When I try to parse the JSON into a user
    Then a JSON syntax error should be reported

  Scenario: Leave out missing values by default
    Given a user named "Ann" aged 30 without a nickname
    When I convert the user to JSON
    Then the JSON should be:
      """
      {"name":"Ann","age":30}
      """

  Scenario: Include missing values when requested
    Given a user named "Ann" aged 30 without a nickname
    And Gson is configured to include null values
    When I convert the user to JSON
    Then the JSON should be:
      """
      {"name":"Ann","nickname":null,"age":30}
      """