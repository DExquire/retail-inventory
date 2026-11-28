package com.portfolio.retail.service;

import com.portfolio.retail.dto.PageResponse;
import com.portfolio.retail.dto.ProductRequest;
import com.portfolio.retail.dto.ProductResponse;
import com.portfolio.retail.dto.StatsResponse;
import com.portfolio.retail.dto.StockMovementRequest;
import com.portfolio.retail.dto.StockMovementResponse;
import com.portfolio.retail.exception.InsufficientStockException;
import com.portfolio.retail.exception.ResourceNotFoundException;
import com.portfolio.retail.mapper.ProductMapper;
import com.portfolio.retail.mapper.StockMovementMapper;
import com.portfolio.retail.model.Product;
import com.portfolio.retail.model.StockMovement;
import com.portfolio.retail.repo.ProductRepository;
import com.portfolio.retail.repo.StockMovementRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repo;
    private final StockMovementRepository movements;

    public ProductServiceImpl(ProductRepository repo, StockMovementRepository movements) {
        this.repo = repo;
        this.movements = movements;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> list(String category, String q, Pageable pageable) {
        return PageResponse.of(
                repo.search(emptyToNull(category), emptyToNull(q), pageable).map(ProductMapper::toResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        return repo.findById(id).map(ProductMapper::toResponse)
                .orElseThrow(() -> notFound(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> lowStock() {
        return repo.findLowStock().stream().map(ProductMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StatsResponse stats() {
        List<Product> all = repo.findAll();
        BigDecimal inventoryValue = all.stream()
                .map(p -> p.getPrice().multiply(BigDecimal.valueOf(p.getStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long low = all.stream().filter(Product::isLowStock).count();
        long categories = all.stream().map(Product::getCategory).filter(c -> c != null && !c.isBlank()).distinct().count();
        return new StatsResponse(all.size(), low, categories, inventoryValue);
    }

    @Override
    public ProductResponse create(ProductRequest request) {
        Product saved = repo.save(ProductMapper.toEntity(request));
        return ProductMapper.toResponse(saved);
    }

    @Override
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = repo.findById(id).orElseThrow(() -> notFound(id));
        ProductMapper.apply(product, request);
        return ProductMapper.toResponse(repo.save(product));
    }

    @Override
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw notFound(id);
        }
        repo.deleteById(id);
    }

    @Override
    public StockMovementResponse recordMovement(Long productId, StockMovementRequest request) {
        Product product = repo.findById(productId).orElseThrow(() -> notFound(productId));

        int delta = request.type().isInbound() ? request.quantity() : -request.quantity();
        int newStock = product.getStock() + delta;
        if (newStock < 0) {
            throw new InsufficientStockException(
                    "Not enough stock: have " + product.getStock() + ", requested " + request.quantity());
        }

        product.setStock(newStock);
        repo.save(product);

        StockMovement movement = movements.save(
                new StockMovement(product, request.type(), delta, newStock, request.reason()));
        return StockMovementMapper.toResponse(movement);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockMovementResponse> movements(Long productId) {
        if (!repo.existsById(productId)) {
            throw notFound(productId);
        }
        return movements.findByProductIdOrderByCreatedAtDesc(productId).stream()
                .map(StockMovementMapper::toResponse).toList();
    }

    private static ResourceNotFoundException notFound(Long id) {
        return new ResourceNotFoundException("Product " + id + " not found");
    }

    private static String emptyToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
