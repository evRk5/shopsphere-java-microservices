package com.portfolio.shopsphere.inventory.api;

import com.portfolio.shopsphere.inventory.domain.StockItem;

public record StockResponse(String sku, int availableQuantity, int reservedQuantity) {
    public static StockResponse from(StockItem item) {
        return new StockResponse(item.getSku(), item.getAvailableQuantity(), item.getReservedQuantity());
    }
}
