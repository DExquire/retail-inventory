package com.portfolio.retail.repo;

import com.portfolio.retail.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("""
            select p from Product p
            where (:category is null or lower(p.category) = lower(:category))
              and (:q is null or (
                   lower(p.name) like lower(concat('%', :q, '%'))
                or lower(p.sku) like lower(concat('%', :q, '%'))
                or lower(coalesce(p.supplier, '')) like lower(concat('%', :q, '%'))
              ))
            """)
    Page<Product> search(@Param("category") String category, @Param("q") String q, Pageable pageable);

    @Query("select p from Product p where p.stock <= p.reorderLevel order by p.stock asc")
    List<Product> findLowStock();
}
