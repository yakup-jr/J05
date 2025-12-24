package ru.teamscore.scoreboard;

import com.jakewharton.picnic.*;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class FlightsTable {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private FlightsTable() {
    }

    public static String displayTable(List<FlightInfo> flights) {
        Table.Builder tableBuilder = new Table.Builder();

        TableSection.Builder header = new TableSection.Builder()
            .addRow(
                "Время вылета", "Время прибытия",
                "Аэропорт вылета", "Аэропорт прибытия",
                "Город вылета", "Город прибытия",
                "Модель самолета", "Статус"
            );
        tableBuilder.setHeader(header.build());

        TableSection.Builder body = new TableSection.Builder();
        for (FlightInfo f : flights) {
            body.addRow(
                f.scheduled_departure().format(TIME_FORMATTER),
                f.scheduled_arrival().format(TIME_FORMATTER),
                f.departure_airport(),
                f.arrival_airport(),
                f.departure_city(),
                f.arrival_city(),
                f.model(),
                f.status()
            );
        }
        tableBuilder.setBody(body.build());

        tableBuilder.setTableStyle(new TableStyle.Builder()
            .setBorder(true)
            .setBorderStyle(BorderStyle.Solid)
            .build());

        return tableBuilder.build().toString();
    }
}
