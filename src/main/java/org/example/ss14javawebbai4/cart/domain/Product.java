package org.example.ss14javawebbai4.cart.domain;

public record Product(
        long id,
        String name,
        int availableStock,
        int reservedStock,
        boolean active
) {
}

