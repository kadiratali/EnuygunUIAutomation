Feature: Enuygun Flight Search Regression Set


  @FlightSearch @TimeFilter @Smoke @C2323898
  Scenario: Verify flight search functionality with time filtering
    When user selects round-trip flight option
    And user enters "departure" city as "İstanbul"
    And user enters "arrival" city as "Ankara"
    And user selects "departure" date as "15/03/2025"
    And user selects "return" date as "20/03/2025"
    And user clicks search flights button
    When user applies departure time filter from "10:00" to "18:00"
    Then all displayed flights should have departure times between "10:00 AM" and "18:00 PM"
    And search results should match the selected route "Istanbul" to "Ankara"


  @FlightSearch @price-sorting @Smoke @C2323800
  Scenario: Validate price sorting functionality for specific airline
    When user selects round-trip flight option
    And user enters "departure" city as "İstanbul"
    And user enters "arrival" city as "Ankara"
    And user clicks search flights button
    When user applies departure time filter from "10:00" to "18:00"
    And I select "Turkish Airlines" from airline filter
    Then only "Turkish Airlines" flights should be displayed
    And the flight prices should be sorted in ascending order