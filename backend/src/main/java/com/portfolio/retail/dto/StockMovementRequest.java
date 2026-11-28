package com.portfolio.retail.dto;

import com.portfolio.retail.model.MovementType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Records a stock movement. Quantity is always a positive magnitude;
 *  the direction (in/out) is derived from the movement type. */
public record StockMovementRequest(
        @NotNull MovementType type,
        @Positive int quantity,
        @Size(max = 200) String reason
) {}
