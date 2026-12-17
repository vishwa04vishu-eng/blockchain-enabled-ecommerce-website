package com.vishwa.ecommerce.dto;

import java.math.BigDecimal;

import com.vishwa.ecommerce.entity.OrderItem;

public class SellerOrderItemResponse {

    private Long productId;
    private String productName;
    private BigDecimal unitPrice;
    private int quantity;
    private BigDecimal lineTotal;

    private SellerOrderItemResponse() {
    }

    public static SellerOrderItemResponse from(OrderItem item) {
        SellerOrderItemResponse response = new SellerOrderItemResponse();
        response.productId = item.getProduct().getId();
        response.productName = item.getProductName();
        response.unitPrice = item.getUnitPrice();
        response.quantity = item.getQuantity();
        response.lineTotal = item.getLineTotal();
        return response;
    }

    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public BigDecimal getLineTotal() { return lineTotal; }
}