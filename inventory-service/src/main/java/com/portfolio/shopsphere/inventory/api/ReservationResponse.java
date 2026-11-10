package com.portfolio.shopsphere.inventory.api;

import java.time.Instant;
import java.util.UUID;
import com.portfolio.shopsphere.inventory.domain.InventoryReservation;
import com.portfolio.shopsphere.inventory.domain.ReservationStatus;

public record ReservationResponse(UUID orderId, String sku, int quantity, ReservationStatus status, Instant createdAt) {
    public static ReservationResponse from(InventoryReservation reservation) {
        return new ReservationResponse(reservation.getOrderId(), reservation.getSku(), reservation.getQuantity(),
                reservation.getStatus(), reservation.getCreatedAt());
    }
}
