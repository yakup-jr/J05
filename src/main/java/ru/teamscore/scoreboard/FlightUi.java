package ru.teamscore.scoreboard;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

import static ru.teamscore.scoreboard.ArrivalsDeparturesDao.getFlightsInfo;
import static ru.teamscore.scoreboard.FlightsTable.displayTable;

public class FlightUi {
    private static final DateTimeFormatter USER_FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.println("Flights table\nInput airport code:");
            String airportCode = sc.nextLine();

            System.out.println("Input date (yyyy-MM-dd):");
            LocalDate date = LocalDate.parse(sc.nextLine(), USER_FORMATTER);

            List<FlightInfo> flights = getFlightsInfo(airportCode, date);
            System.out.println(displayTable(flights));

        } catch (Exception e) {
            System.out.printf("Error: %s%n", e.getMessage());
        }
    }

}
