package com.portfolio.shopsphere.inventory.api;

import java.util.UUID;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class InventoryRequests {
    private InventoryRequests() {
    }

    public record SetStockRequest(@Min(0) int quantity) {
    }

    public record ReserveStockRequest(
            @NotNull UUID orderId,
            @NotBlank @Size(max = 40) String sku,
            @Min(1) int quantity
    ) {
    }
}
