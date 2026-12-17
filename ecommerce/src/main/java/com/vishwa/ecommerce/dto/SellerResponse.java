package com.vishwa.ecommerce.dto;

import java.time.LocalDateTime;

import com.vishwa.ecommerce.entity.Seller;

public class SellerResponse {

    private Long id;
    private String storeName;
    private String description;
    private String phone;
    private Long categoryId;
    private String categoryName;
    private String ownerName;
    private LocalDateTime createdAt;

    private SellerResponse() {
    }

    public static SellerResponse from(Seller seller) {
        SellerResponse response = new SellerResponse();
        response.id = seller.getId();
        response.storeName = seller.getStoreName();
        response.description = seller.getDescription();
        response.phone = seller.getPhone();
        response.categoryId = seller.getAllowedCategory().getId();
        response.categoryName = seller.getAllowedCategory().getName();
        response.ownerName = seller.getUser().getName();
        response.createdAt = seller.getCreatedAt();
        return response;
    }

    public Long getId() { return id; }
    public String getStoreName() { return storeName; }
    public String getDescription() { return description; }
    public String getPhone() { return phone; }
    public Long getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public String getOwnerName() { return ownerName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}