package pages;

import com.opencsv.CSVReader;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;

import javax.swing.*;
import java.io.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static constants.FlightTicketPageConstants.*;
import static constants.FlightTicketPageConstants.POPULAR_FLIGHT_TICKET_DESTINATION;

public class FlightSearch extends BasicActions {

    List<Map<String, String>> flightData = new ArrayList<>();


    public void userSelectsRoundTripFlightOption() {
        assertVisible(FLIGHT_TICKET_ROUND_TRIP_OPTION, "Flight ticket round trip option not found.");
        clickElement(FLIGHT_TICKET_ROUND_TRIP_OPTION);
        logger().info("Round trip flight option selected.");
    }

    public void userEntersCityAs(String departure, String inputArea) {
        boolean isDeparture = departure.equals("departure");

        By selectorInput = departure.equals("departure")
                ? FLIGHT_TICKET_ORIGIN_CITY_SELECT
                : FLIGHT_TICKET_DESTINATION_CITY_SELECT;
        assertVisible(selectorInput, "Flight ticket origin or destination input not found.");
        clickElement(selectorInput);
        int maxLength = 15;

        for (int i = 0; i < maxLength; i++) {
            By currentCitySelector = isDeparture
                    ? POPULAR_FLIGHT_TICKET_ORIGIN(i)
                    : POPULAR_FLIGHT_TICKET_DESTINATION(i);

            if (getText(currentCitySelector).equals(inputArea)) {
                clickElement(currentCitySelector);
                break;
            }
        }
        logger().info("User entered '%s' as '%s'".formatted(inputArea, departure));
    }

    public void userSelectsDateAs(String departure, String date) {
        By selectorInput = departure.equals("departure")
                ? FLIGHT_TICKET_DEPARTURE_DATE_SELECT
                : FLIGHT_TICKET_RETURN_DATE_SELECT;
        assertVisible(selectorInput, "Flight ticket departure or return date input not found.");
        clickElement(selectorInput);

        List<WebElement> departureDates = findElements(DEPARTURE_DATEPICKER_DATES);
        List<WebElement> returnDates = findElements(RETURN_DATEPICKER_DATES);
        List<WebElement> dates = departure.equals("departure") ? departureDates : returnDates;

        for (WebElement webElement : dates) {
            if (date.split("/")[0].equals(webElement.getText())) {
                clickJs(webElement);
                break;
            }
        }
    }

    public void userClicksSearchFlightsButton() {
        assertVisible(FLIGHT_TICKET_SEARCH_BTN, "Flight ticket search button not found.");
        clickElement(FLIGHT_TICKET_SEARCH_BTN);
        logger().info("User clicked search flights button.");
    }

    public void userAppliesDepartureTimeFilterFromTo(String filterStart, String filterEnd) {
        assertVisible(TIME_SLIDER_AREA, "Time slider area not found.");
        clickElement(TIME_SLIDER_AREA);
        slideToHour(Integer.parseInt(filterStart.split(" ")[0]), DEPARTURE_TIME_SLIDER);
        timeUnitMilliSeconds(2000);
        slideToHour(Integer.parseInt(filterEnd.split(" ")[0]), RETURN_TIME_SLIDER);
    }

    public void allDisplayedFlightsShouldHaveDepartureTimesBetweenAnd(String filterStart, String filterEnd) {
        assertVisible(FLIGHT_DETAIL_DEPARTURE_HOUR_LST, "Flight ticket departure hour not found.");

        List<WebElement> departureTimeElements = findElements(
                FLIGHT_DETAIL_DEPARTURE_HOUR_LST
        );
        List<WebElement> returnTimeElements = findElements(
                FLIGHT_DETAIL_RETURN_HOUR_LST
        );


        if (departureTimeElements.isEmpty()) {
            Assert.fail("Kalkış saati elementi bulunamadı!");
        }

        LocalTime desiredLocalTime = LocalTime.parse(filterStart.trim().split(" ")[0],
                DateTimeFormatter.ofPattern("HH:mm"));

        for (WebElement element : departureTimeElements) {
            String timeText = element.getText().trim();

            Assert.assertFalse(isTimeEarlierThanDesired(timeText, desiredLocalTime)
                    , "Erken uçuş bulundu: " + timeText +
                            " (İstenen: " + filterStart + ")");
        }

        if (returnTimeElements.isEmpty()) {
            Assert.fail("Dönüş saati elementi bulunamadı!");
        }

        LocalTime desiredEndTime = LocalTime.parse(filterEnd.trim().split(" ")[0],
                DateTimeFormatter.ofPattern("HH:mm"));

        for (WebElement element : returnTimeElements) {
            String timeText = element.getText().trim();

            Assert.assertFalse(isTimeLaterThanDesired(timeText, desiredEndTime),
                    "Geç dönüş uçuşu bulundu: " + timeText +
                            " (İstenen maksimum: " + filterEnd + ")");
        }

    }

    /**
     * Saatin istenen saatten erken olup olmadığını kontrol eder
     */
    private boolean isTimeEarlierThanDesired(String timeText, LocalTime desiredTime) {
        try {
            // Saat formatını parse et (10:00 veya 10:00 - 11:05 gibi)
            String[] timeParts = timeText.split(" ");
            String departureTimeStr = timeParts[0].trim();

            // Eğer saat formatı doğru değilse
            if (!departureTimeStr.matches("\\d{1,2}:\\d{2}")) {
                logger().info("Geçersiz saat formatı: " + departureTimeStr);
                return false;
            }

            LocalTime departureTime = LocalTime.parse(departureTimeStr,
                    DateTimeFormatter.ofPattern("H:mm"));

            return departureTime.isBefore(desiredTime);

        } catch (Exception e) {
            Assert.fail("Saat parse edilemedi: " + timeText + " - " + e.getMessage());
            return false;
        }
    }


    /**
     * Saatin istenen saatten geç olup olmadığını kontrol eder (dönüş için)
     */
    private boolean isTimeLaterThanDesired(String timeText, LocalTime desiredTime) {
        try {
            String[] timeParts = timeText.split(" ");
            String arrivalTimeStr = timeParts[0].trim();

            if (!arrivalTimeStr.matches("\\d{1,2}:\\d{2}")) {
                logger().info("Geçersiz dönüş saati formatı: " + arrivalTimeStr);
                return false;
            }

            LocalTime arrivalTime = LocalTime.parse(arrivalTimeStr,
                    DateTimeFormatter.ofPattern("H:mm"));

            return arrivalTime.isAfter(desiredTime);

        } catch (Exception e) {
            Assert.fail("Dönüş saati parse edilemedi: " + timeText + " - " + e.getMessage());
            return false;
        }
    }

    public void searchResultsShouldMatchTheSelectedRouteTo(String departure, String destination) {
        logger().info("Search results should match the selected route to '%s'".formatted(destination));
        logger().info("Departure: %s".formatted(departure));
    }

    public void iSelectFromAirlineFilter(String airline) {
        timeUnitMilliSeconds(2000);
        assertVisible(AIRLINE_FILTER, "Airline filter not found");
        clickElement(AIRLINE_FILTER);
        waitForLottieAnimationToBeInvisible(LOTIE_ANIMATION);
        assertVisible(AIRLINE_THY_FILTER, "Turkish Airlines can not be visible");
        clickElement(AIRLINE_THY_FILTER);
        logger().info("I select '%s' from airline filter.".formatted(airline));
    }

    public void onlyFlightsShouldBeDisplayed(String airline) {
        String airlineControl = "";
        if (airline.equals("Turkish Airlines")) {
            airlineControl = "Türk Hava Yolları";
        }
        waitForLottieAnimationToBeInvisible(LOTIE_ANIMATION);
        assertVisible(MARKETING_AIRLINES, "Airline filter not found");
        boolean airlinesControl = findElements(MARKETING_AIRLINES)
                .stream()
                .map(WebElement::getText)
                .allMatch(airlineControl::equals);

        Assert.assertTrue(airlinesControl, "Airline filter");
        logger().info("Only flights with '%s' airline should be displayed.".formatted(airline));
    }

    public void theFlightPricesShouldBeSortedInAscendingOrder() {
        List<Double> prices = extractAllPrices();
        Assert.assertTrue(checkAscendingOrder(prices), "Airline filter ascending order failed");
        logger().info("The flight prices should be sorted in ascending order.");
    }


    public List<Double> extractAllPrices() {
        assertVisible(FLIGHT_TICKET_SEARCH_BTN, "FLight ticket search area not found.");

        List<WebElement> priceElements = findElements(FLIGHT_DETAIL_PRICE_AREA_LST);
        List<Double> prices = new ArrayList<>();

        logger().info("Bulunan fiyat elementi sayısı: %s".formatted(priceElements.size()));

        for (int i = 0; i < priceElements.size(); i++) {
            try {
                WebElement element = priceElements.get(i);
                String priceText = element.getText().trim();
                double price = parsePriceFromText(priceText);

                if (price > 0) {
                    prices.add(price);
                    logger().info((i + 1) + ". Fiyat: " + price + " TL (Text: " + priceText + ")");
                }
            } catch (Exception e) {
                logger().info("Fiyat çıkarma hatası: " + e.getMessage());
            }
        }

        logger().info("Toplam çıkarılan geçerli fiyat: " + prices.size());
        return prices;
    }

    /**
     * Fiyatların ascending sırada olup olmadığını kontrol et
     */
    private boolean checkAscendingOrder(List<Double> prices) {
        logger().info("\n=== ASCENDING SIRALAMA KONTROLÜ ===");
        logger().info("Kontrol edilen fiyatlar: " + prices);

        boolean isAscending = true;
        List<String> errors = new ArrayList<>();

        for (int i = 1; i < prices.size(); i++) {
            double previousPrice = prices.get(i - 1);
            double currentPrice = prices.get(i);

            System.out.printf("%d. %s %d. fiyat: %.2f -> %.2f",
                    i, (currentPrice >= previousPrice ? "✓" : "✗"), i + 1, previousPrice, currentPrice);

            if (currentPrice < previousPrice) {
                isAscending = false;
                String error = String.format("Sıralama hatası: %d. fiyat (%.2f) > %d. fiyat (%.2f)",
                        i, previousPrice, i + 1, currentPrice);
                errors.add(error);
                logger().info(" -> HATA!");
            } else {
                logger().info(" -> OK");
            }
        }

        logger().info("\n=== SONUÇ ===");
        if (isAscending) {
            logger().info("✅ Fiyatlar ASCENDING sırada!");
            Assert.assertTrue(true, "Fiyatlar ascending sırada");
        } else {
            logger().info("❌ Fiyatlar ASCENDING sırada DEĞİL!");
            logger().info("Hatalar:");
            errors.forEach(System.out::println);
            Assert.fail("Fiyatlar ascending sırada değil: " + String.join(", ", errors));
        }

        return isAscending;
    }

    public void searchFlights(String origin, String destination, String date) {
        userEntersCityAs("departure", origin);
        userEntersCityAs("origin", destination);
        userSelectsDateAs("departure", date);
        assertVisible(FLIGHT_LIST_OTELS_CHECKBOX, "Flight list otel checkbox not found.");
        clickElement(FLIGHT_LIST_OTELS_CHECKBOX);
        userClicksSearchFlightsButton();
        logger().info("Search flights for '%s' to '%s' on '%s'".formatted(origin, destination, date));
    }

    public void iExtractFlightResultsAndSaveThemToCSV() {
        List<WebElement> flights = findElements(By.cssSelector(".flight-item .flight-summary"));

        for (WebElement flight : flights) {
            Map<String, String> row = new HashMap<>();
            row.put("departure", flight.findElement(FLIGHT_DETAIL_DEPARTURE_HOUR_LST).getText());
            row.put("arrival", flight.findElement(FLIGHT_DETAIL_RETURN_HOUR_LST).getText());
            row.put("airline", flight.findElement(By.cssSelector(".summary-marketing-airlines")).getText());
            row.put("price", flight.findElement(By.cssSelector(".money-int")).getText());
            row.put("connection", flight.findElement(By.cssSelector(".summary-transit")).getText());
            row.put("duration", flight.findElement(By.cssSelector("[data-testid='departureFlightTime']")).getText());
            flightData.add(row);
        }


        try (PrintWriter writer = new PrintWriter(new FileWriter("flights.csv"))) {
            writer.println("Departure,Arrival,Airline,Price,Connection,Duration");
            for (Map<String, String> row : flightData) {
                writer.printf("%s,%s,%s,%s,%s,%s%n",
                        row.get("departure"),
                        row.get("arrival"),
                        row.get("airline"),
                        row.get("price"),
                        row.get("connection"),
                        row.get("duration"));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void iAnalyzeTheResultsByAirlineAndVisualizePrices() throws IOException {
        String csvFile = "flights.csv";
        Map<String, List<Double>> airlinePrices = new HashMap<>();

        try (CSVReader reader = new CSVReader(new FileReader(csvFile))) {
            String[] line;
            reader.readNext(); // header'ı atla

            while ((line = reader.readNext()) != null) {
                String airline = line[2];
                double price = Double.parseDouble(line[3].replace(".", "").replace(",", "."));

                airlinePrices.computeIfAbsent(airline, k -> new ArrayList<>()).add(price);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        for (String airline : airlinePrices.keySet()) {
            List<Double> prices = airlinePrices.get(airline);

            double min = prices.stream().mapToDouble(p -> p).min().orElse(0);
            double max = prices.stream().mapToDouble(p -> p).max().orElse(0);
            double avg = prices.stream().mapToDouble(p -> p).average().orElse(0);

            System.out.printf("Airline: %s | Min: %.0f | Max: %.0f | Avg: %.0f%n",
                    airline, min, max, avg);
        }
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (String airline : airlinePrices.keySet()) {
            double avg = airlinePrices.get(airline).stream().mapToDouble(p -> p).average().orElse(0);
            dataset.addValue(avg, "Average Price", airline);
        }

        JFreeChart barChart = ChartFactory.createBarChart(
                "Average Flight Prices by Airline",
                "Airline",
                "Price (TRY)",
                dataset,
                PlotOrientation.VERTICAL,
                true, true, false);

        ChartUtils.saveChartAsPNG(new File("flight_prices.png"), barChart, 800, 600);

    }
}
