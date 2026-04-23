package org.example.ss14javawebbai4.cart;

import org.example.ss14javawebbai4.cart.domain.ReservationStatus;
import org.example.ss14javawebbai4.cart.dto.ReservationResponse;
import org.example.ss14javawebbai4.cart.dto.ReserveRequest;
import org.example.ss14javawebbai4.cart.service.CartReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CartReservationServiceIntegrationTest {

    @Autowired
    private CartReservationService service;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void reserveThenConfirm_shouldMoveReservedToSold() {
        ReserveRequest request = new ReserveRequest(
                "u01",
                "s01",
                List.of(new ReserveRequest.ReserveItem(1L, 2))
        );

        ReservationResponse reserved = service.reserve(request);
        service.confirmPayment(reserved.reservationId());

        Integer available = jdbcTemplate.queryForObject(
                "SELECT available_stock FROM products WHERE id = 1", Integer.class);
        Integer reservedStock = jdbcTemplate.queryForObject(
                "SELECT reserved_stock FROM products WHERE id = 1", Integer.class);
        Integer soldStock = jdbcTemplate.queryForObject(
                "SELECT sold_stock FROM products WHERE id = 1", Integer.class);
        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM cart_reservations WHERE id = ?", String.class, reserved.reservationId().toString());

        assertEquals(48, available);
        assertEquals(0, reservedStock);
        assertEquals(2, soldStock);
        assertEquals(ReservationStatus.CONFIRMED.name(), status);
    }

    @Test
    void reserveThenExpireBatch_shouldReleaseStockBack() {
        ReserveRequest request = new ReserveRequest(
                "u02",
                "s02",
                List.of(new ReserveRequest.ReserveItem(2L, 3))
        );
        ReservationResponse reserved = service.reserve(request);

        UUID id = reserved.reservationId();
        jdbcTemplate.update("UPDATE cart_reservations SET expires_at = DATEADD('MINUTE', -16, CURRENT_TIMESTAMP) WHERE id = ?", id.toString());

        int count = service.expireBatch(50);

        Integer available = jdbcTemplate.queryForObject(
                "SELECT available_stock FROM products WHERE id = 2", Integer.class);
        Integer reservedStock = jdbcTemplate.queryForObject(
                "SELECT reserved_stock FROM products WHERE id = 2", Integer.class);
        String status = jdbcTemplate.queryForObject(
                "SELECT status FROM cart_reservations WHERE id = ?", String.class, id.toString());

        assertEquals(1, count);
        assertEquals(30, available);
        assertEquals(0, reservedStock);
        assertEquals(ReservationStatus.EXPIRED.name(), status);
    }
}

