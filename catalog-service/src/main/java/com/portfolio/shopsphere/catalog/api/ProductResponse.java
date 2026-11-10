package com.portfolio.shopsphere.catalog.api;

import java.math.BigDecimal;
import java.time.Instant;
import com.portfolio.shopsphere.catalog.domain.Product;

public record ProductResponse(
        Long id,
        String sku,
        String name,
        String description,
        BigDecimal price,
        boolean active,
        Instant createdAt
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getSku(), product.getName(),
                product.getDescription(), product.getPrice(), product.isActive(), product.getCreatedAt());
    }
}
