package com.portfolio.shopsphere.order.client;

import java.math.BigDecimal;

public record CatalogProduct(Long id, String sku, String name, String description, BigDecimal price, boolean active) {
}
