package com.portfolio.retail.dto;

import java.math.BigDecimal;
import java.time.Instant;

/** Outgoing representation of a product. */
public record ProductResponse(
        Long id,
        String name,
        String sku,
        String category,
        BigDecimal price,
        int stock,
        int reorderLevel,
        String supplier,
        boolean lowStock,
        Instant updatedAt
) {}
