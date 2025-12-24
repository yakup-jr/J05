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
    private static final Dotenv DOTENV = Dotenv.load();
    private static final String QUERY = """
        select dep_air.city as departure_city, airpor.city as arrival_city,
            r.departure_airport, r.arrival_airport,
            f.scheduled_departure, f.scheduled_arrival, f.status, airpl.model
        from bookings.flights f
        join bookings.routes r on f.route_no = r.route_no
        join bookings.airports airpor on r.arrival_airport = airpor.airport_code
        join bookings.airports dep_air on r.departure_airport = dep_air.airport_code
        join bookings.airplanes airpl on r.airplane_code = airpl.airplane_code
        where (r.departure_airport = ? or r.arrival_airport = ?)
            and (f.scheduled_departure::date = ? or f.scheduled_arrival::date = ?)
        order by f.scheduled_departure, f.scheduled_arrival
        """;

    private ArrivalsDeparturesDao() {
    }

    public static List<FlightInfoModel> getFlightsInfo(String airportCode, LocalDate date)
        throws SQLException {
        List<FlightInfoModel> flights = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(DOTENV.get("DB_URL"),
            DOTENV.get("DB_USER"), DOTENV.get("DB_PASSWORD"));
             PreparedStatement ps = conn.prepareStatement(QUERY)) {
            conn.setReadOnly(true);

            ps.setString(1, airportCode);
            ps.setString(2, airportCode);
            ps.setDate(3, Date.valueOf(date));
            ps.setDate(4, Date.valueOf(date));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    flights.add(new FlightInfoModel(
                        LocalDateTime.parse(rs.getString("scheduled_departure"), FORMATTER),
                        LocalDateTime.parse(rs.getString("scheduled_arrival"), FORMATTER),
                        rs.getString("departure_airport"), rs.getString("arrival_airport"),
                        rs.getString("departure_city"), rs.getString("arrival_city"),
                        rs.getString("model"), rs.getString("status")));
                }
            }
            return flights;
        }
    }
}
