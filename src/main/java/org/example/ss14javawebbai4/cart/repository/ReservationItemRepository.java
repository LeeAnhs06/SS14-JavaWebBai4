package org.example.ss14javawebbai4.cart.repository;

import org.example.ss14javawebbai4.cart.domain.ReservationItem;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@Repository
public class ReservationItemRepository {

    private final JdbcTemplate jdbcTemplate;

    public ReservationItemRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void saveAll(List<ReservationItem> items) {
        String sql = """
                INSERT INTO reservation_items(reservation_id, product_id, quantity)
                VALUES (?, ?, ?)
                """;
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                ReservationItem item = items.get(i);
                ps.setString(1, item.reservationId().toString());
                ps.setLong(2, item.productId());
                ps.setInt(3, item.quantity());
            }

            @Override
            public int getBatchSize() {
                return items.size();
            }
        });
    }

    public List<ReservationItem> findByReservationId(UUID reservationId) {
        String sql = """
                SELECT reservation_id, product_id, quantity
                FROM reservation_items
                WHERE reservation_id = ?
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new ReservationItem(
                UUID.fromString(rs.getString("reservation_id")),
                rs.getLong("product_id"),
                rs.getInt("quantity")
        ), reservationId.toString());
    }
}

