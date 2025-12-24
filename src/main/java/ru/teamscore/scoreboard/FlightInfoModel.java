package ru.teamscore.scoreboard;

public record FlightInfoModel(java.time.LocalDateTime scheduled_departure,
                              java.time.LocalDateTime scheduled_arrival,
                              String departure_airport, String arrival_airport,
                              String departure_city, String arrival_city,
                              String model, String status) {
}
