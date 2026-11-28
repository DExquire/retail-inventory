package com.portfolio.retail.mapper;

import com.portfolio.retail.dto.StockMovementResponse;
import com.portfolio.retail.model.StockMovement;

public final class StockMovementMapper {

    private StockMovementMapper() {}

    public static StockMovementResponse toResponse(StockMovement m) {
        return new StockMovementResponse(
                m.getId(),
                m.getProduct().getId(),
                m.getProduct().getName(),
                m.getType(),
                m.getQuantity(),
                m.getResultingStock(),
                m.getReason(),
                m.getCreatedAt()
        );
    }
}
