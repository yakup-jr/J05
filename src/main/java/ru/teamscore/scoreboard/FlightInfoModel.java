package ru.teamscore.scoreboard;

public record FlightInfoModel(java.time.LocalDateTime scheduledDeparture,
                              java.time.LocalDateTime scheduledArrival,
                              String departureAirport, String arrivalAirport,
                              String departureCity, String arrivalCity,
                              String model, String status) {
}
