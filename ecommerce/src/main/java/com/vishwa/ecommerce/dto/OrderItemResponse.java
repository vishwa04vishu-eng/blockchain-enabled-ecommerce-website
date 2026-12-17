package com.vishwa.ecommerce.dto;

import java.math.BigDecimal;

import com.vishwa.ecommerce.entity.OrderItem;

public class OrderItemResponse {

    private Long productId;
    private String productName;
    private BigDecimal unitPrice;
    private int quantity;
    private BigDecimal lineTotal;

    private OrderItemResponse() {
    }

    public static OrderItemResponse from(OrderItem item) {
        OrderItemResponse r = new OrderItemResponse();
        r.productId = item.getProduct().getId();
        r.productName = item.getProductName();
        r.unitPrice = item.getUnitPrice();
        r.quantity = item.getQuantity();
        r.lineTotal = item.getLineTotal();
        return r;
    }

    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public BigDecimal getLineTotal() { return lineTotal; }
}