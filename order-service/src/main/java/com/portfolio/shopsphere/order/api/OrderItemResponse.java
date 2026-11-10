package com.portfolio.shopsphere.order.api;

import java.math.BigDecimal;
import com.portfolio.shopsphere.order.domain.OrderLine;

public record OrderItemResponse(String sku, String productName, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
    public static OrderItemResponse from(OrderLine item) {
        return new OrderItemResponse(item.getSku(), item.getProductName(), item.getQuantity(),
                item.getUnitPrice(), item.getLineTotal());
    }
}
