package org.example.ss14javawebbai4.cart.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public record CartReservation(
        UUID id,
        String userId,
        String sessionId,
        ReservationStatus status,
        LocalDateTime expiresAt,
        String reason,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

