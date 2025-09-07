package constants;

import org.openqa.selenium.By;

public class FlightTicketPageConstants {
    private FlightTicketPageConstants() {

    }

    public static final By FLIGHT_TICKET_ROUND_TRIP_OPTION = By.cssSelector("[data-testid='search-round-trip-text']");
    public static final By FLIGHT_TICKET_ORIGIN_CITY_SELECT = By.cssSelector("[data-testid='endesign-flight-origin-autosuggestion-input']");
    public static final By FLIGHT_TICKET_DESTINATION_CITY_SELECT = By.cssSelector("[data-testid='endesign-flight-destination-autosuggestion-input']");
    public static final By FLIGHT_TICKET_DEPARTURE_DATE_SELECT = By.cssSelector("[data-testid='enuygun-homepage-flight-departureDate-input-comp']");
    public static final By FLIGHT_TICKET_RETURN_DATE_SELECT = By.cssSelector("[data-testid='enuygun-homepage-flight-returnDate-input-comp']");
    public static final By FLIGHT_TICKET_SEARCH_BTN = By.cssSelector("[data-testid='enuygun-homepage-flight-submitButton']");

    public static By POPULAR_FLIGHT_TICKET_ORIGIN(int nth) {
        return By.cssSelector("[data-testid='flight-search-popular-item-origin-" + nth + "']");
    }

    public static By POPULAR_FLIGHT_TICKET_DESTINATION(int nth) {
        return By.cssSelector("[data-testid='flight-search-popular-item-destination-" + nth + "']");
    }

    public static final By AIRLINE_FILTER = By.cssSelector(".ctx-filter-airline");
    public static final By AIRLINE_THY_FILTER = By.cssSelector("[for='TKairlines']");
    public static final By LOTIE_ANIMATION = By.cssSelector("#lotie-animation");
    public static final By MARKETING_AIRLINES = By.cssSelector(".summary-marketing-airlines");
    public static final By DEPARTURE_DATEPICKER_DATES = By.cssSelector("[data-testid='enuygun-homepage-flight-departureDate-datepicker-calendar-month']:nth-of-type(1) [data-testid='datepicker-active-day'] ");
    public static final By RETURN_DATEPICKER_DATES = By.cssSelector("[data-testid='enuygun-homepage-flight-returnDate-datepicker-calendar-month']:nth-of-type(2) [data-testid='datepicker-active-day'] ");
    public static final By DEPARTURE_TIME_SLIDER = By.cssSelector("[data-testid='departureDepartureTimeSlider'] .rc-slider-handle-1");
    public static final By RETURN_TIME_SLIDER = By.cssSelector("[data-testid='departureArrivalTimeSlider'] .rc-slider-handle-2");
    public static final By TIME_SLIDER_AREA = By.cssSelector(".ctx-filter-departure-return-time .card-title");
    public static final By FLIGHT_DETAIL_PRICE_AREA_LST = By.cssSelector(".money-int");
    public static final By FLIGHT_DETAIL_DEPARTURE_HOUR_LST = By.cssSelector("[data-testid='departureTime']");
    public static final By FLIGHT_DETAIL_RETURN_HOUR_LST = By.cssSelector("[data-testid='arrivalTime']");
    public static final By FLIGHT_LIST_OTELS_CHECKBOX = By.cssSelector("[aria-describedby=\"Bu tarihler için otelleri de listele\"] [data-testid='flight-oneWayCheckbox-span']");

}
