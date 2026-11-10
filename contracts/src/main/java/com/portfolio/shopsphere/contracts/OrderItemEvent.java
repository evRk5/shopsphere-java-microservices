package com.portfolio.shopsphere.contracts;

import java.math.BigDecimal;

public record OrderItemEvent(
        String sku,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
}
