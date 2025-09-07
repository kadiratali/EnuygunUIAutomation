Feature: Critical Path - Complete Flight Booking Journey
  As a customer visiting Enuygun website
  I want to search, select and book a flight ticket
  So that I can complete my travel reservation successfully

  Background:
    And the page loads completely without errors

  @critical-path @end-to-end @booking-flow
  Scenario: Complete flight booking journey from search to reservation
    Given I am planning to travel from "Istanbul" to "Ankara"
    And my departure date is "15/12/2025"
    And my return date is "20/12/2025"
    And I am traveling with "1" adult passenger

    When I enter the flight search details:
      | field           | value       |
      | departure_city  | Istanbul    |
      | arrival_city    | Ankara      |
      | departure_date  | 15/12/2025  |
      | return_date     | 20/12/2025  |
      | passenger_count | 1 Adult     |
      | cabin_class     | Economy     |

    And I click the search button
    And I wait for search results to load completely
    Then I should see flight search results displayed
    And the results should contain flights for the selected route
    And each flight result should display:
      | element          | visibility |
      | departure_time   | visible    |
      | arrival_time     | visible    |
      | airline_name     | visible    |
      | price           | visible    |
      | duration        | visible    |

    When I select the first available flight option
    And I proceed to flight details page
    Then I should see detailed flight information
    And I should see pricing breakdown
    And I should see passenger information form

    When I fill in passenger details:
      | field           | value                    |
      | first_name      | Automation               |
      | last_name       | Test                     |
      | email           | test@enuygun.com         |
      | phone_number    | +90 555 123 4567         |
      | birth_date      | 01/01/1990               |
      | identity_number | 12345678901              |
      | gender          | Male                     |

    And I accept terms and conditions
    And I proceed to payment page
    Then I should be redirected to payment section
    And I should see booking summary with correct details:
      | field               | expected_value |
      | departure_city      | Istanbul       |
      | arrival_city        | Ankara         |
      | departure_date      | 15/12/2025     |
      | return_date         | 20/12/2025     |
      | passenger_name      | Automation Test |
      | passenger_count     | 1              |

    And I should see payment options available
    And the total price should be displayed correctly
    And all booking information should be accurate

    # Critical Validations Throughout the Journey
    Then I verify the critical path validations:
      | validation_point              | criteria                           |
      | search_functionality          | results loaded within 10 seconds  |
      | flight_selection              | details displayed correctly        |
      | passenger_form               | all fields accept valid input      |
      | price_consistency            | same price throughout journey      |
      | data_persistence            | user inputs maintained             |
      | error_handling              | no errors during process           |

    And the booking journey should be completed successfully
    And all user data should be validated and secure
    And the system should be ready for payment processing

  # Edge Cases for Critical Path
  @critical-path @validation @error-handling
  Scenario: Critical path with validation errors and recovery
    Given I am on the flight search page
    When I attempt to search without entering required information
    Then I should see appropriate validation messages
    And the form should highlight missing fields
    And I should be able to correct the errors and proceed

    When I enter valid search criteria and proceed
    And I select a flight option
    But I enter invalid passenger information:
      | field           | invalid_value    |
      | email           | invalid-email    |
      | phone_number    | 123             |
      | identity_number | 123             |
    Then I should see field-specific error messages
    And I should be able to correct the information
    And continue with the booking process

  @critical-path @performance @load-testing
  Scenario: Critical path performance validation
    Given I am measuring the critical path performance
    When I perform the complete booking journey
    Then each step should complete within acceptable timeframes:
      | step                    | max_time_seconds |
      | homepage_load          | 5                |
      | search_execution       | 10               |
      | results_display        | 8                |
      | flight_selection       | 3                |
      | passenger_form_load    | 5                |
      | payment_page_load      | 7                |
    And the total journey should complete within 45 seconds
    And there should be no performance bottlenecks

  @critical-path @data-integrity @security
  Scenario: Critical path data integrity and security validation
    Given I am completing the flight booking journey
    When I enter sensitive passenger information
    Then the data should be transmitted securely
    And personal information should be properly validated
    And the booking data should remain consistent throughout
    And no sensitive data should be exposed in URLs or logs
    And the session should be properly maintained

  @critical-path @mobile @responsive
  Scenario: Critical path on mobile devices
    Given I am using the website on a mobile device
    When I perform the complete booking journey
    Then all critical path elements should be mobile-responsive
    And the booking flow should work seamlessly on mobile
    And touch interactions should be optimized
    And the mobile experience should match desktop functionality

  @critical-path @cross-browser @compatibility
  Scenario: Critical path browser compatibility
    Given I am testing the critical path across different browsers
    When I complete the booking journey in each browser
    Then the functionality should work consistently
    And there should be no browser-specific issues
    And the user experience should be uniform across platforms