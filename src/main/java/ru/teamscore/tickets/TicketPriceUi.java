package ru.teamscore.tickets;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

import static ru.teamscore.tickets.TicketPriceDao.getTotalAmount;
import static ru.teamscore.tickets.TicketPriceDao.updatePriceAndTotalAmount;

public class TicketPriceUi {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.println("Введите номер рейса:");
            int routeNo = sc.nextInt();
            sc.nextLine();
            System.out.println("Введите класс обслуживания:");
            String fareConditions = sc.nextLine();
            System.out.println("Введите дату:");
            LocalDate date = LocalDate.parse(sc.nextLine(), FORMATTER);
            System.out.println("Введите новую цена за билет: ");
            BigDecimal price = new BigDecimal(sc.nextLine());
            List<BigDecimal> totalAmountBeforeUpdate =
                getTotalAmount(routeNo, fareConditions, date);
            System.out.println(totalAmountBeforeUpdate.size());
            System.out.println(totalAmountBeforeUpdate);

            updatePriceAndTotalAmount(routeNo, fareConditions, date, price);

            List<BigDecimal> totalAmountAfterUpdate = getTotalAmount(routeNo, fareConditions, date);
            System.out.println(totalAmountAfterUpdate.size());
            System.out.println(totalAmountAfterUpdate);
        } catch (SQLException e) {
            System.out.printf("SQl error %s", e.getMessage());
        }
    }

}
