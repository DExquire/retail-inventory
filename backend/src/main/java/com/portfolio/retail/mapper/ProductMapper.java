package com.portfolio.retail.mapper;

import com.portfolio.retail.dto.ProductRequest;
import com.portfolio.retail.dto.ProductResponse;
import com.portfolio.retail.model.Product;

/** Maps between the Product entity and its API DTOs. */
public final class ProductMapper {

    private ProductMapper() {}

    public static ProductResponse toResponse(Product p) {
        return new ProductResponse(
                p.getId(), p.getName(), p.getSku(), p.getCategory(),
                p.getPrice(), p.getStock(), p.getReorderLevel(), p.getSupplier(),
                p.isLowStock(), p.getUpdatedAt()
        );
    }

    public static Product toEntity(ProductRequest r) {
        Product p = new Product();
        apply(p, r);
        return p;
    }

    public static void apply(Product p, ProductRequest r) {
        p.setName(r.name());
        p.setSku(r.sku());
        p.setCategory(r.category());
        p.setPrice(r.price());
        p.setStock(r.stock());
        p.setReorderLevel(r.reorderLevel());
        p.setSupplier(r.supplier());
    }
}
