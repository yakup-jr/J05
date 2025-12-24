package ru.teamscore.scoreboard;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ArrivalsDeparturesDao {
    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ssX");
    private static final Dotenv dotenv = Dotenv.load();

    private static final String QUERY =
        "SELECT dep_air.city AS departure_city, airpor.city AS arrival_city, " +
            "r.departure_airport, r.arrival_airport, " +
            "f.scheduled_departure, f.scheduled_arrival, f.status, airpl.model " +
            "FROM bookings.flights f " +
            "JOIN bookings.routes r ON f.route_no = r.route_no " +
            "JOIN bookings.airports airpor ON r.arrival_airport = airpor.airport_code " +
            "JOIN bookings.airports dep_air ON r.departure_airport = dep_air.airport_code " +
            "JOIN bookings.airplanes airpl ON r.airplane_code = airpl.airplane_code " +
            "WHERE (r.departure_airport = ? OR r.arrival_airport = ?) " +
            "AND (f.scheduled_departure::date = ? OR f.scheduled_arrival::date = ?) " +
            "ORDER BY f.scheduled_departure, f.scheduled_arrival";

    private ArrivalsDeparturesDao() {
    }

    public static List<FlightInfo> getFlightsInfo(String airportCode, LocalDate date)
        throws SQLException {
        List<FlightInfo> flights = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(dotenv.get("DB_URL"),
            dotenv.get("DB_USER"), dotenv.get("DB_PASSWORD"));
             PreparedStatement ps = conn.prepareStatement(QUERY)) {

            ps.setString(1, airportCode);
            ps.setString(2, airportCode);
            ps.setDate(3, Date.valueOf(date));
            ps.setDate(4, Date.valueOf(date));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    flights.add(new FlightInfo(
                        LocalDateTime.parse(rs.getString("scheduled_departure"), FORMATTER),
                        LocalDateTime.parse(rs.getString("scheduled_arrival"), FORMATTER),
                        rs.getString("departure_airport"),
                        rs.getString("arrival_airport"),
                        rs.getString("departure_city"),
                        rs.getString("arrival_city"),
                        rs.getString("model"),
                        rs.getString("status")
                    ));
                }
            }
            return flights;
        }
    }
}
