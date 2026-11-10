package com.portfolio.shopsphere.catalog.api;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class ProductRequests {
    private ProductRequests() {
    }

    public record CreateProductRequest(
            @NotBlank @Size(max = 40) String sku,
            @NotBlank @Size(max = 160) String name,
            @Size(max = 2000) String description,
            @NotNull @DecimalMin("0.01") BigDecimal price
    ) {
    }

    public record UpdateProductRequest(
            @NotBlank @Size(max = 160) String name,
            @Size(max = 2000) String description,
            @NotNull @DecimalMin("0.01") BigDecimal price
    ) {
    }
}
