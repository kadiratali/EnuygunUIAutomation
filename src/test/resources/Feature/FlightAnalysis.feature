Feature: Flight search analysis on Enuygun

  Scenario Outline: Search flights and extract data
    When I search for flights from "<origin>" to "<destination>" on "<date>"
    Then I extract flight results and save them to CSV
    And I analyze the results by airline and visualize prices

    Examples:
      | origin   | destination | date       |
      | İstanbul | Lefkoşa     | 20/09/2025 |
