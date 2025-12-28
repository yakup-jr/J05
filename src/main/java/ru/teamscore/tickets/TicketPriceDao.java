package ru.teamscore.tickets;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static ru.teamscore.shared.ConnectionManager.getConnection;

public class TicketPriceDao {
    private static final String GET_TOTAL_AMOUNT_BY_ROUTE = """
        select b.total_amount
        from bookings.bookings b
        join bookings.tickets t on b.book_ref = t.book_ref
        join bookings.segments s on s.ticket_no = t.ticket_no
        join bookings.flights f on s.flight_id = f.flight_id
        where f.flight_id = ?
          and s.fare_conditions = ?
          and b.book_date::date = ?
        """;

    private static final String UPDATE_TOTAL_AMOUNT = """
        update bookings.bookings b
        set total_amount = total_amount + diff_table.total_diff
        from (
            select t.book_ref, sum(? - s.price) as total_diff
            from bookings.segments s
            join bookings.tickets t on s.ticket_no = t.ticket_no
            join bookings.bookings b2 on t.book_ref = b2.book_ref
            join bookings.flights f on s.flight_id = f.flight_id
            where f.flight_id = ?
              and s.fare_conditions = ?
              and b2.book_date::date = ?
            group by t.book_ref
        ) as diff_table
        where b.book_ref = diff_table.book_ref
        """;

    private static final String UPDATE_PRICE = """
        update bookings.segments s
        set price = ?
        from bookings.tickets t
        join bookings.bookings b on t.book_ref = b.book_ref
        where s.ticket_no = t.ticket_no
            and s.flight_id = ?
            and s.fare_conditions = ?
            and b.book_date::date = ?
        """;

    private TicketPriceDao() {
    }

    public static void updatePriceAndTotalAmount(int flightId, String fareConditions,
                                                 LocalDate date,
                                                 BigDecimal price) throws SQLException {
        try (Connection conn = getConnection()) {
            boolean readOnly = conn.isReadOnly();
            boolean autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement ps1 = conn.prepareStatement(UPDATE_TOTAL_AMOUNT);
                 PreparedStatement ps2 = conn.prepareStatement(UPDATE_PRICE)) {

                ps1.setBigDecimal(1, price);
                ps1.setInt(2, flightId);
                ps1.setString(3, fareConditions);
                ps1.setDate(4, Date.valueOf(date));
                ps1.executeUpdate();

                ps2.setBigDecimal(1, price);
                ps2.setInt(2, flightId);
                ps2.setString(3, fareConditions);
                ps2.setDate(4, Date.valueOf(date));
                ps2.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setReadOnly(readOnly);
                conn.setAutoCommit(autoCommit);
            }
        }
    }

    public static List<BigDecimal> getTotalAmount(int flightId, String fareConditions,
                                                  LocalDate date)
        throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(GET_TOTAL_AMOUNT_BY_ROUTE)) {
            boolean readOnly = conn.isReadOnly();
            conn.setReadOnly(true);

            ps.setInt(1, flightId);
            ps.setString(2, fareConditions);
            ps.setDate(3, Date.valueOf(date));

            List<BigDecimal> totalAmounts = new ArrayList<>();

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    totalAmounts.add(rs.getBigDecimal("total_amount"));
                }
            } finally {
                conn.setReadOnly(readOnly);
            }

            return totalAmounts;
        }
    }

}
