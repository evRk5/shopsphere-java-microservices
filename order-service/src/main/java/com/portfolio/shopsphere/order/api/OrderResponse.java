package com.portfolio.shopsphere.order.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import com.portfolio.shopsphere.order.domain.PurchaseOrder;
import com.portfolio.shopsphere.order.domain.OrderStatus;

public record OrderResponse(
        UUID id,
        String customerEmail,
        OrderStatus status,
        BigDecimal totalAmount,
        Instant createdAt,
        List<OrderItemResponse> items
) {
    public static OrderResponse from(PurchaseOrder order) {
        return new OrderResponse(order.getId(), order.getCustomerEmail(), order.getStatus(),
                order.getTotalAmount(), order.getCreatedAt(),
                order.getItems().stream().map(OrderItemResponse::from).toList());
    }
}
