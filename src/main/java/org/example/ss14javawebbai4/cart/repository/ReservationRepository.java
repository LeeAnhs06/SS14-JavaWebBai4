package org.example.ss14javawebbai4.cart.repository;

import org.example.ss14javawebbai4.cart.domain.CartReservation;
import org.example.ss14javawebbai4.cart.domain.ReservationStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ReservationRepository {

    private final JdbcTemplate jdbcTemplate;

    public ReservationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public UUID create(String userId, String sessionId, LocalDateTime expiresAt) {
        UUID id = UUID.randomUUID();
        String sql = """
                INSERT INTO cart_reservations(id, user_id, session_id, status, expires_at, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """;
        jdbcTemplate.update(sql, id.toString(), userId, sessionId, ReservationStatus.ACTIVE.name(), Timestamp.valueOf(expiresAt));
        return id;
    }

    public Optional<CartReservation> findByIdForUpdate(UUID id) {
        String sql = """
                SELECT id, user_id, session_id, status, expires_at, reason, created_at, updated_at
                FROM cart_reservations
                WHERE id = ?
                FOR UPDATE
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new CartReservation(
                UUID.fromString(rs.getString("id")),
                rs.getString("user_id"),
                rs.getString("session_id"),
                ReservationStatus.valueOf(rs.getString("status")),
                rs.getTimestamp("expires_at").toLocalDateTime(),
                rs.getString("reason"),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getTimestamp("updated_at").toLocalDateTime()
        ), id.toString()).stream().findFirst();
    }

    public void updateStatus(UUID id, ReservationStatus status, String reason) {
        String sql = """
                UPDATE cart_reservations
                SET status = ?,
                    reason = ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;
        jdbcTemplate.update(sql, status.name(), reason, id.toString());
    }

    public List<UUID> findExpiredActiveIds(LocalDateTime now, int limit) {
        String sql = """
                SELECT id
                FROM cart_reservations
                WHERE status = ?
                  AND expires_at <= ?
                ORDER BY expires_at
                LIMIT ?
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> UUID.fromString(rs.getString("id")),
                ReservationStatus.ACTIVE.name(), Timestamp.valueOf(now), limit);
    }
}

