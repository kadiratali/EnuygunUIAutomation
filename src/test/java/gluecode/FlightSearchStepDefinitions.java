package gluecode;

import io.cucumber.java.PendingException;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.FlightSearch;

import java.io.IOException;

public class FlightSearchStepDefinitions {
    FlightSearch flightSearchPage = new FlightSearch();


    @When("user selects round-trip flight option")
    public void userSelectsRoundTripFlightOption() {
        flightSearchPage.userSelectsRoundTripFlightOption();
    }

    @And("user enters {string} city as {string}")
    public void userEntersCityAs(String departure, String inputArea) {
        flightSearchPage.userEntersCityAs(departure, inputArea);
    }

    @And("user selects {string} date as {string}")
    public void userSelectsDateAs(String departure, String date) {
        flightSearchPage.userSelectsDateAs(departure, date);
    }

    @And("user clicks search flights button")
    public void userClicksSearchFlightsButton() {
        flightSearchPage.userClicksSearchFlightsButton();
    }

    @When("user applies departure time filter from {string} to {string}")
    public void userAppliesDepartureTimeFilterFromTo(String filterStart, String filterEnd) {
        flightSearchPage.userAppliesDepartureTimeFilterFromTo(filterStart, filterEnd);
    }

    @Then("all displayed flights should have departure times between {string} and {string}")
    public void allDisplayedFlightsShouldHaveDepartureTimesBetweenAnd(String filterStart, String filterEnd) {
        flightSearchPage.allDisplayedFlightsShouldHaveDepartureTimesBetweenAnd(filterStart, filterEnd);
    }

    @And("search results should match the selected route {string} to {string}")
    public void searchResultsShouldMatchTheSelectedRouteTo(String departure, String destination) {
        flightSearchPage.searchResultsShouldMatchTheSelectedRouteTo(departure, destination);
    }

    @And("I select {string} from airline filter")
    public void iSelectFromAirlineFilter(String airline) {
        flightSearchPage.iSelectFromAirlineFilter(airline);
    }

    @Then("only {string} flights should be displayed")
    public void onlyFlightsShouldBeDisplayed(String airline) {
        flightSearchPage.onlyFlightsShouldBeDisplayed(airline);
    }

    @And("the flight prices should be sorted in ascending order")
    public void theFlightPricesShouldBeSortedInAscendingOrder() {
        flightSearchPage.theFlightPricesShouldBeSortedInAscendingOrder();
    }

    @When("I search for flights from {string} to {string} on {string}")
    public void searchFlights(String origin, String destination, String date) {
        flightSearchPage.searchFlights(origin, destination, date);
    }

    @Then("I extract flight results and save them to CSV")
    public void iExtractFlightResultsAndSaveThemToCSV() {
        flightSearchPage.iExtractFlightResultsAndSaveThemToCSV();
    }

    @And("I analyze the results by airline and visualize prices")
    public void iAnalyzeTheResultsByAirlineAndVisualizePrices() throws IOException {
        flightSearchPage.iAnalyzeTheResultsByAirlineAndVisualizePrices();
    }
}
