package com.portfolio.retail.dto;

import java.math.BigDecimal;

public record StatsResponse(
        long totalProducts,
        long lowStockCount,
        long categories,
        BigDecimal inventoryValue
) {}
