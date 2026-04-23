package org.example.ss14javawebbai4.cart.scheduler;

import org.example.ss14javawebbai4.cart.service.CartReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReservationExpirationScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReservationExpirationScheduler.class);

    private final CartReservationService service;

    public ReservationExpirationScheduler(CartReservationService service) {
        this.service = service;
    }

    @Scheduled(fixedDelayString = "${reservation.scan-delay-ms:30000}")
    public void releaseExpiredReservations() {
        int released = service.expireBatch(200);
        if (released > 0) {
            LOGGER.info("Released {} expired reservations", released);
        }
    }
}

