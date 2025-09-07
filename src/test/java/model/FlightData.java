package model;

import java.time.LocalTime;
import java.util.Objects;

public class FlightData {
    private String departureTime;
    private String arrivalTime;
    private String airline;
    private double price;
    private String connectionInfo;
    private String flightDuration;
    private String route;
    private String date;

    // Constructors
    public FlightData() {
    }

    public FlightData(String departureTime, String arrivalTime, String airline,
                      double price, String connectionInfo, String flightDuration,
                      String route, String date) {
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.airline = airline;
        this.price = price;
        this.connectionInfo = connectionInfo;
        this.flightDuration = flightDuration;
        this.route = route;
        this.date = date;
    }

    // Getters and Setters
    public String getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(String departureTime) {
        this.departureTime = departureTime;
    }

    public String getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(String arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public String getAirline() {
        return airline;
    }

    public void setAirline(String airline) {
        this.airline = airline;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getConnectionInfo() {
        return connectionInfo;
    }

    public void setConnectionInfo(String connectionInfo) {
        this.connectionInfo = connectionInfo;
    }

    public String getFlightDuration() {
        return flightDuration;
    }

    public void setFlightDuration(String flightDuration) {
        this.flightDuration = flightDuration;
    }

    public String getRoute() {
        return route;
    }

    public void setRoute(String route) {
        this.route = route;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    // Utility methods
    public LocalTime getDepartureTimeAsLocalTime() {
        try {
            return LocalTime.parse(departureTime.replace(":", ":"));
        } catch (Exception e) {
            return LocalTime.of(0, 0);
        }
    }

    public int getHourOfDay() {
        return getDepartureTimeAsLocalTime().getHour();
    }

    public String getTimeSlot() {
        int hour = getHourOfDay();
        if (hour >= 6 && hour < 12) return "Sabah";
        else if (hour >= 12 && hour < 18) return "Öğleden Sonra";
        else if (hour >= 18 && hour < 24) return "Akşam";
        else return "Gece";
    }

    public boolean isDirect() {
        return connectionInfo == null || connectionInfo.toLowerCase().contains("direkt")
                || connectionInfo.toLowerCase().contains("direct");
    }

    @Override
    public String toString() {
        return String.format("FlightData{airline='%s', price=%.2f, departure='%s', arrival='%s', duration='%s', connection='%s'}",
                airline, price, departureTime, arrivalTime, flightDuration, connectionInfo);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FlightData that = (FlightData) o;
        return Double.compare(that.price, price) == 0 &&
                Objects.equals(departureTime, that.departureTime) &&
                Objects.equals(arrivalTime, that.arrivalTime) &&
                Objects.equals(airline, that.airline);
    }

    @Override
    public int hashCode() {
        return Objects.hash(departureTime, arrivalTime, airline, price);
    }
}
