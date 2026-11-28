package com.portfolio.retail.service;

import com.portfolio.retail.dto.StatsResponse;
import com.portfolio.retail.dto.StockMovementRequest;
import com.portfolio.retail.dto.StockMovementResponse;
import com.portfolio.retail.exception.InsufficientStockException;
import com.portfolio.retail.exception.ResourceNotFoundException;
import com.portfolio.retail.model.MovementType;
import com.portfolio.retail.model.Product;
import com.portfolio.retail.repo.ProductRepository;
import com.portfolio.retail.repo.StockMovementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    ProductRepository repo;

    @Mock
    StockMovementRepository movements;

    @InjectMocks
    ProductServiceImpl service;

    @Test
    void getThrowsWhenMissing() {
        when(repo.findById(42L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.get(42L));
    }

    @Test
    void statsComputeInventoryValueAndLowStock() {
        Product a = new Product("A", "S-1", "Cat1", new BigDecimal("2.00"), 10, 3, "x"); // value 20
        Product b = new Product("B", "S-2", "Cat2", new BigDecimal("5.00"), 2, 4, "y");  // value 10, low stock
        when(repo.findAll()).thenReturn(List.of(a, b));

        StatsResponse stats = service.stats();

        assertEquals(2, stats.totalProducts());
        assertEquals(1, stats.lowStockCount());
        assertEquals(2, stats.categories());
        assertEquals(new BigDecimal("30.00"), stats.inventoryValue());
    }

    @Test
    void saleReducesStockAndRecordsSignedMovement() {
        Product p = new Product("A", "S-1", "C", new BigDecimal("1.00"), 5, 1, "x");
        when(repo.findById(1L)).thenReturn(Optional.of(p));
        when(movements.save(any())).thenAnswer(inv -> inv.getArgument(0));

        StockMovementResponse r = service.recordMovement(1L, new StockMovementRequest(MovementType.SALE, 3, "order #1"));

        assertEquals(2, p.getStock());
        assertEquals(-3, r.quantity());
        assertEquals(2, r.resultingStock());
    }

    @Test
    void sellingMoreThanAvailableIsRejected() {
        Product p = new Product("A", "S-1", "C", new BigDecimal("1.00"), 2, 1, "x");
        when(repo.findById(1L)).thenReturn(Optional.of(p));

        assertThrows(InsufficientStockException.class,
                () -> service.recordMovement(1L, new StockMovementRequest(MovementType.SALE, 5, null)));
    }
}
