package com.portfolio.retail.service;

import com.portfolio.retail.dto.PageResponse;
import com.portfolio.retail.dto.ProductRequest;
import com.portfolio.retail.dto.ProductResponse;
import com.portfolio.retail.dto.StatsResponse;
import com.portfolio.retail.dto.StockMovementRequest;
import com.portfolio.retail.dto.StockMovementResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {
    PageResponse<ProductResponse> list(String category, String q, Pageable pageable);
    ProductResponse get(Long id);
    List<ProductResponse> lowStock();
    StatsResponse stats();
    ProductResponse create(ProductRequest request);
    ProductResponse update(Long id, ProductRequest request);
    void delete(Long id);

    /** Apply a stock movement (sale/receipt/return/write-off) and record it in the ledger. */
    StockMovementResponse recordMovement(Long productId, StockMovementRequest request);

    /** Movement history for a product (most recent first). */
    List<StockMovementResponse> movements(Long productId);
}
