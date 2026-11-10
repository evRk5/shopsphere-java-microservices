package com.portfolio.shopsphere.contracts;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderCreatedEvent(
        UUID eventId,
        UUID orderId,
        String customerEmail,
        BigDecimal totalAmount,
        Instant createdAt,
        List<OrderItemEvent> items
) {
}
