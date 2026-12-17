package com.vishwa.ecommerce.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // ----- SNAPSHOT: copied at purchase time, never changes afterwards -----
    @Column(name = "product_name", nullable = false, length = 150)
    private String productName;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "line_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal lineTotal;

    @Column(name = "seller_id_snapshot")
    private Long sellerIdSnapshot;

    @Column(name = "seller_store_name_snapshot", length = 120)
    private String sellerStoreNameSnapshot;

    public OrderItem() {
    }

    public OrderItem(Product product, String productName, BigDecimal unitPrice,
                     int quantity, BigDecimal lineTotal) {
        this(product, productName, unitPrice, quantity, lineTotal, null, null);
    }

    public OrderItem(Product product, String productName, BigDecimal unitPrice,
                     int quantity, BigDecimal lineTotal, Long sellerIdSnapshot,
                     String sellerStoreNameSnapshot) {
        this.product = product;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.lineTotal = lineTotal;
        this.sellerIdSnapshot = sellerIdSnapshot;
        this.sellerStoreNameSnapshot = sellerStoreNameSnapshot;
    }

    public Long getId() { return id; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public Product getProduct() { return product; }

    public String getProductName() { return productName; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public BigDecimal getLineTotal() { return lineTotal; }
    public Long getSellerIdSnapshot() { return sellerIdSnapshot; }
    public String getSellerStoreNameSnapshot() { return sellerStoreNameSnapshot; }
}