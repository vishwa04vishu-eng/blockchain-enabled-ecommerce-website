package com.vishwa.ecommerce.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.vishwa.ecommerce.entity.Product;

public class ProductResponse {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private int stockQuantity;
    private boolean inStock;
    private String imageUrl;
    private Long categoryId;
    private String categoryName;
    private Long sellerId;
    private String sellerStoreName;
    private LocalDateTime createdAt;

    private ProductResponse() {
    }

    // Must be called inside a transaction, because product.getCategory() is LAZY
    public static ProductResponse from(Product p) {
        ProductResponse r = new ProductResponse();
        r.id = p.getId();
        r.name = p.getName();
        r.description = p.getDescription();
        r.price = p.getPrice();
        r.stockQuantity = p.getStockQuantity();
        r.inStock = p.getStockQuantity() > 0;
        r.imageUrl = p.getImageUrl();
        if (p.getCategory() != null) {
            r.categoryId = p.getCategory().getId();
            r.categoryName = p.getCategory().getName();
        }
        if (p.getSeller() != null) {
            r.sellerId = p.getSeller().getId();
            r.sellerStoreName = p.getSeller().getStoreName();
        }
        r.createdAt = p.getCreatedAt();
        return r;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public int getStockQuantity() { return stockQuantity; }
    public boolean isInStock() { return inStock; }
    public String getImageUrl() { return imageUrl; }
    public Long getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public Long getSellerId() { return sellerId; }
    public String getSellerStoreName() { return sellerStoreName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}