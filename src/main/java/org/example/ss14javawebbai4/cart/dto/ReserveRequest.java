package org.example.ss14javawebbai4.cart.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record ReserveRequest(
        @NotBlank String userId,
        @NotBlank String sessionId,
        @NotEmpty List<@Valid ReserveItem> items
) {
    public record ReserveItem(
            @NotNull @Positive Long productId,
            @NotNull @Positive Integer quantity
    ) {
    }
}

