package com.portfolio.retail.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/** Incoming payload for creating/updating a product (API-first, validated). */
public record ProductRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 60) String sku,
        @Size(max = 60) String category,
        @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal price,
        @PositiveOrZero int stock,
        @PositiveOrZero int reorderLevel,
        @Size(max = 120) String supplier
) {}
