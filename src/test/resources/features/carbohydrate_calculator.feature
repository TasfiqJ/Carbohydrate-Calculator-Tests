Feature: Carbohydrate Calculator

  # TC-01
  Scenario: Calculate carbs for Male with US Units using default BMR formula
    Given the user navigates to the Carbohydrate Calculator page
    When the user selects "US Units"
    And the user enters age "30"
    And the user selects gender "Male"
    And the user enters height feet "5" and inches "10"
    And the user enters weight in pounds "160"
    And the user selects activity level "Moderate"
    And the user clicks Calculate
    Then the results section should be displayed
    And the results should show a calorie value greater than 0

  # TC-02
  Scenario: Calculate carbs for Female with Metric Units
    Given the user navigates to the Carbohydrate Calculator page
    When the user selects "Metric Units"
    And the user enters age "30"
    And the user selects gender "Female"
    And the user enters height in cm "165"
    And the user enters weight in kg "65"
    And the user selects activity level "Light"
    And the user clicks Calculate
    Then the results section should be displayed
    And the results should show a calorie value greater than 0

  # TC-04 through TC-07: Age boundary validation using Scenario Outline
  Scenario Outline: Age boundary validation
    Given the user navigates to the Carbohydrate Calculator page
    When the user selects "Metric Units"
    And the user enters age "<age>"
    And the user selects gender "Male"
    And the user enters height in cm "175"
    And the user enters weight in kg "75"
    And the user selects activity level "Moderate"
    And the user clicks Calculate
    Then the result should be "<outcome>"

    Examples:
      | age | outcome |
      | 17  | error   |
      | 18  | success |
      | 80  | success |
      | 81  | error   |

  # TC-14
  Scenario: Higher activity level produces strictly higher calorie output
    Given the user navigates to the Carbohydrate Calculator page
    When the user selects "Metric Units"
    And the user enters age "30"
    And the user selects gender "Male"
    And the user enters height in cm "175"
    And the user enters weight in kg "75"
    And the user calculates for all activity levels
    Then each activity level should produce strictly higher calories than the previous

  # TC-17
  Scenario: Switching from US to Metric updates form fields correctly
    Given the user navigates to the Carbohydrate Calculator page
    When the user selects "US Units"
    Then the height fields should show feet and inches
    And the weight field should show pounds
    When the user selects "Metric Units"
    Then the height field should show centimeters
    And the weight field should show kilograms
