package ru.teamscore.scoreboard;

import com.jakewharton.picnic.*;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class FlightsTable {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final CellStyle HEADER_CELL_STYLE = new CellStyle.Builder()
        .setPadding(2)
        .setBorder(true)
        .setAlignment(TextAlignment.MiddleCenter)
        .build();
    private static final CellStyle BODY_CELL_STYLE = new CellStyle.Builder()
        .setPadding(1)
        .setBorder(true)
        .setAlignment(TextAlignment.MiddleCenter)
        .build();

    private FlightsTable() {
    }

    public static String displayTable(List<FlightInfoModel> flights) {
        TableSection.Builder headerBuilder = new TableSection.Builder()
            .setCellStyle(HEADER_CELL_STYLE)
            .addRow("Время вылета", "Время прибытия",
                "Аэропорт вылета", "Аэропорт прибытия",
                "Город вылета", "Город прибытия",
                "Модель самолета", "Статус");

        TableSection.Builder bodyBuilder = new TableSection.Builder()
            .setCellStyle(BODY_CELL_STYLE);
        for (FlightInfoModel f : flights) {
            bodyBuilder.addRow(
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

        Table table = new Table.Builder()
            .setHeader(headerBuilder.build())
            .setBody(bodyBuilder.build())
            .setTableStyle(new TableStyle.Builder()
                .setBorder(true)
                .setBorderStyle(BorderStyle.Solid)
                .build())
            .build();

        return table.toString();
    }
}
