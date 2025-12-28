package ru.teamscore.scoreboard;

import com.jakewharton.picnic.*;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class FlightsTable {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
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
                f.scheduledDeparture().format(FORMATTER),
                f.scheduledArrival().format(FORMATTER),
                f.departureAirport(),
                f.arrivalAirport(),
                f.departureCity(),
                f.arrivalCity(),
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
