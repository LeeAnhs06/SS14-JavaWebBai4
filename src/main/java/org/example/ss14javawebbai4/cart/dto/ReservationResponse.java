package org.example.ss14javawebbai4.cart.dto;

import org.example.ss14javawebbai4.cart.domain.ReservationStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record ReservationResponse(
        UUID reservationId,
        ReservationStatus status,
        LocalDateTime expiresAt,
        String message
) {
}

