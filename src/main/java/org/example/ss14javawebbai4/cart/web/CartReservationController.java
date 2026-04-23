package org.example.ss14javawebbai4.cart.web;

import jakarta.validation.Valid;
import org.example.ss14javawebbai4.cart.dto.ReservationResponse;
import org.example.ss14javawebbai4.cart.dto.ReserveRequest;
import org.example.ss14javawebbai4.cart.service.CartReservationService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/reservations")
public class CartReservationController {

    private final CartReservationService service;

    public CartReservationController(CartReservationService service) {
        this.service = service;
    }

    @PostMapping("/reserve")
    public ReservationResponse reserve(@Valid @RequestBody ReserveRequest request) {
        return service.reserve(request);
    }

    @PostMapping("/{reservationId}/confirm")
    public ReservationResponse confirm(@PathVariable UUID reservationId) {
        return service.confirmPayment(reservationId);
    }

    @PostMapping("/{reservationId}/cancel")
    public ReservationResponse cancel(@PathVariable UUID reservationId) {
        return service.cancel(reservationId);
    }
}

