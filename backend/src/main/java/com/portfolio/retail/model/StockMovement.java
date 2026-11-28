package com.portfolio.retail.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

/** An immutable ledger entry: one change to a product's stock (audit trail). */
@Entity
@Table(name = "stock_movements")
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MovementType type;

    /** Signed delta actually applied to stock (e.g. -3 for a sale of 3). */
    @Column(nullable = false)
    private int quantity;

    /** Stock level immediately after this movement (snapshot). */
    @Column(name = "resulting_stock", nullable = false)
    private int resultingStock;

    private String reason;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    public StockMovement() {}

    public StockMovement(Product product, MovementType type, int quantity, int resultingStock, String reason) {
        this.product = product;
        this.type = type;
        this.quantity = quantity;
        this.resultingStock = resultingStock;
        this.reason = reason;
    }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public MovementType getType() { return type; }
    public int getQuantity() { return quantity; }
    public int getResultingStock() { return resultingStock; }
    public String getReason() { return reason; }
    public Instant getCreatedAt() { return createdAt; }
}
