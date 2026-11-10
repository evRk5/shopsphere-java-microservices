package com.portfolio.shopsphere.order.client;

import java.util.UUID;

public record InventoryReservationRequest(UUID orderId, String sku, int quantity) {
}
