package com.portfolio.retail.web;

import com.portfolio.retail.dto.PageResponse;
import com.portfolio.retail.dto.ProductRequest;
import com.portfolio.retail.dto.ProductResponse;
import com.portfolio.retail.dto.StatsResponse;
import com.portfolio.retail.dto.StockMovementRequest;
import com.portfolio.retail.dto.StockMovementResponse;
import com.portfolio.retail.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Products", description = "Inventory product catalogue")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List products (paged, filterable by category and free-text query)")
    public PageResponse<ProductResponse> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return service.list(category, q, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single product by id")
    public ProductResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping("/low-stock")
    @Operation(summary = "Products at or below their reorder level")
    public List<ProductResponse> lowStock() {
        return service.lowStock();
    }

    @GetMapping("/stats")
    @Operation(summary = "Aggregate inventory statistics")
    public StatsResponse stats() {
        return service.stats();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a product")
    public ProductResponse create(@Valid @RequestBody ProductRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing product")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a product")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PostMapping("/{id}/movements")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Record a stock movement (sale / receipt / return / write-off)")
    public StockMovementResponse recordMovement(@PathVariable Long id, @Valid @RequestBody StockMovementRequest request) {
        return service.recordMovement(id, request);
    }

    @GetMapping("/{id}/movements")
    @Operation(summary = "Stock movement history for a product")
    public List<StockMovementResponse> movements(@PathVariable Long id) {
        return service.movements(id);
    }
}
