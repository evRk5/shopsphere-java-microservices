package com.portfolio.shopsphere.inventory.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "stock_items")
public class StockItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String sku;

    @Column(nullable = false)
    private int availableQuantity;

    @Column(nullable = false)
    private int reservedQuantity;

    @Version
    private long version;

    protected StockItem() {
    }

    public StockItem(String sku, int availableQuantity) {
        this.sku = sku;
        this.availableQuantity = availableQuantity;
        this.reservedQuantity = 0;
    }

    public void setAvailableQuantity(int quantity) {
        if (quantity < reservedQuantity) {
            throw new IllegalArgumentException("Available quantity cannot be lower than already reserved stock.");
        }
        this.availableQuantity = quantity;
    }

    public void reserve(int quantity) {
        if (quantity < 1 || availableQuantity < quantity) {
            throw new IllegalStateException("Insufficient stock.");
        }
        availableQuantity -= quantity;
        reservedQuantity += quantity;
    }

    public void release(int quantity) {
        if (quantity < 1 || reservedQuantity < quantity) {
            throw new IllegalStateException("Cannot release more stock than is reserved.");
        }
        reservedQuantity -= quantity;
        availableQuantity += quantity;
    }

    public Long getId() { return id; }
    public String getSku() { return sku; }
    public int getAvailableQuantity() { return availableQuantity; }
    public int getReservedQuantity() { return reservedQuantity; }
}
