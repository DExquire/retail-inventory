package com.portfolio.retail.dto;

import com.portfolio.retail.model.MovementType;

import java.time.Instant;

public record StockMovementResponse(
        Long id,
        Long productId,
        String productName,
        MovementType type,
        int quantity,
        int resultingStock,
        String reason,
        Instant createdAt
) {}
