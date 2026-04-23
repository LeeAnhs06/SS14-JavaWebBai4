package org.example.ss14javawebbai4.cart.domain;

import java.util.UUID;

public record ReservationItem(
        UUID reservationId,
        long productId,
        int quantity
) {
}

