package com.portfolio.shopsphere.order.api;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public final class OrderRequests {
    private OrderRequests() {
    }

    public record CreateOrderRequest(
            @NotBlank @Email @Size(max = 254) String customerEmail,
            @NotEmpty @Size(max = 20) List<@Valid OrderItemRequest> items
    ) {
    }

    public record OrderItemRequest(
            @NotBlank @Size(max = 40) String sku,
            @Min(1) int quantity
    ) {
    }
}
