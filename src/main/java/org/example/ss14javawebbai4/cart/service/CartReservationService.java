package org.example.ss14javawebbai4.cart.service;

import org.example.ss14javawebbai4.cart.domain.CartReservation;
import org.example.ss14javawebbai4.cart.domain.ReservationItem;
import org.example.ss14javawebbai4.cart.domain.ReservationStatus;
import org.example.ss14javawebbai4.cart.dto.ReservationResponse;
import org.example.ss14javawebbai4.cart.dto.ReserveRequest;
import org.example.ss14javawebbai4.cart.repository.ProductRepository;
import org.example.ss14javawebbai4.cart.repository.ReservationItemRepository;
import org.example.ss14javawebbai4.cart.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class CartReservationService {

    private final ProductRepository productRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationItemRepository reservationItemRepository;
    private final long ttlMinutes;

    public CartReservationService(
            ProductRepository productRepository,
            ReservationRepository reservationRepository,
            ReservationItemRepository reservationItemRepository,
            @Value("${reservation.ttl-minutes:15}") long ttlMinutes
    ) {
        this.productRepository = productRepository;
        this.reservationRepository = reservationRepository;
        this.reservationItemRepository = reservationItemRepository;
        this.ttlMinutes = ttlMinutes;
    }

    @Transactional
    public ReservationResponse reserve(ReserveRequest request) {
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(ttlMinutes);
        UUID reservationId = reservationRepository.create(request.userId(), request.sessionId(), expiresAt);

        List<ReservationItem> items = new ArrayList<>();
        for (ReserveRequest.ReserveItem item : request.items()) {
            productRepository.lockById(item.productId())
                    .orElseThrow(() -> new NotFoundException("PRODUCT_NOT_FOUND: " + item.productId()));

            int updated = productRepository.reserveStock(item.productId(), item.quantity());
            if (updated == 0) {
                throw new BusinessException("OUT_OF_STOCK_OR_PRODUCT_INACTIVE: " + item.productId());
            }
            items.add(new ReservationItem(reservationId, item.productId(), item.quantity()));
        }

        reservationItemRepository.saveAll(items);
        return new ReservationResponse(reservationId, ReservationStatus.ACTIVE, expiresAt, "RESERVED_15_MINUTES");
    }

    @Transactional
    public ReservationResponse confirmPayment(UUID reservationId) {
        CartReservation reservation = reservationRepository.findByIdForUpdate(reservationId)
                .orElseThrow(() -> new NotFoundException("RESERVATION_NOT_FOUND"));

        if (reservation.status() == ReservationStatus.CONFIRMED) {
            return new ReservationResponse(reservation.id(), reservation.status(), reservation.expiresAt(), "ALREADY_CONFIRMED");
        }
        if (reservation.status() == ReservationStatus.CANCELED || reservation.status() == ReservationStatus.EXPIRED) {
            throw new BusinessException("RESERVATION_NOT_ACTIVE");
        }

        if (reservation.expiresAt().isBefore(LocalDateTime.now())) {
            expireInternal(reservation.id(), "EXPIRED_BEFORE_PAYMENT");
            throw new BusinessException("RESERVATION_EXPIRED");
        }

        List<ReservationItem> items = reservationItemRepository.findByReservationId(reservation.id());
        for (ReservationItem item : items) {
            int updated = productRepository.confirmReservedToSold(item.productId(), item.quantity());
            if (updated == 0) {
                throw new BusinessException("RESERVED_STOCK_INCONSISTENT: " + item.productId());
            }
        }

        reservationRepository.updateStatus(reservation.id(), ReservationStatus.CONFIRMED, "PAYMENT_SUCCESS");
        return new ReservationResponse(reservation.id(), ReservationStatus.CONFIRMED, reservation.expiresAt(), "PAYMENT_CONFIRMED");
    }

    @Transactional
    public ReservationResponse cancel(UUID reservationId) {
        CartReservation reservation = reservationRepository.findByIdForUpdate(reservationId)
                .orElseThrow(() -> new NotFoundException("RESERVATION_NOT_FOUND"));

        if (reservation.status() == ReservationStatus.CANCELED || reservation.status() == ReservationStatus.EXPIRED) {
            return new ReservationResponse(reservation.id(), reservation.status(), reservation.expiresAt(), "ALREADY_RELEASED");
        }
        if (reservation.status() == ReservationStatus.CONFIRMED) {
            throw new BusinessException("RESERVATION_ALREADY_CONFIRMED");
        }

        releaseReservedItems(reservation.id(), "CANCELED_BY_USER", ReservationStatus.CANCELED);
        return new ReservationResponse(reservation.id(), ReservationStatus.CANCELED, reservation.expiresAt(), "CANCELED_AND_RELEASED");
    }

    @Transactional
    public int expireBatch(int batchSize) {
        List<UUID> ids = reservationRepository.findExpiredActiveIds(LocalDateTime.now(), batchSize);
        int released = 0;
        for (UUID id : ids) {
            CartReservation reservation = reservationRepository.findByIdForUpdate(id).orElse(null);
            if (reservation == null || reservation.status() != ReservationStatus.ACTIVE) {
                continue;
            }
            if (reservation.expiresAt().isAfter(LocalDateTime.now())) {
                continue;
            }
            expireInternal(reservation.id(), "AUTO_TIMEOUT_RELEASE");
            released++;
        }
        return released;
    }

    private void expireInternal(UUID reservationId, String reason) {
        releaseReservedItems(reservationId, reason, ReservationStatus.EXPIRED);
    }

    private void releaseReservedItems(UUID reservationId, String reason, ReservationStatus finalStatus) {
        List<ReservationItem> items = reservationItemRepository.findByReservationId(reservationId);
        boolean missingProductRow = false;
        for (ReservationItem item : items) {
            int updated = productRepository.releaseReserved(item.productId(), item.quantity());
            if (updated == 0) {
                // Keep reservation consistent even when product was removed physically.
                missingProductRow = true;
            }
        }
        String finalReason = missingProductRow ? "PRODUCT_ROW_MISSING_" + reason : reason;
        reservationRepository.updateStatus(reservationId, finalStatus, finalReason);
    }
}

