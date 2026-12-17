package com.vishwa.ecommerce.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.vishwa.ecommerce.entity.Order;
import com.vishwa.ecommerce.entity.OrderItem;

public class OrderSummaryResponse {

    private String orderNumber;
    private String status;
    private String customerName;
    private String customerEmail;
    private int totalItems;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;

    private OrderSummaryResponse() {
    }

    public static OrderSummaryResponse from(Order o) {
        OrderSummaryResponse r = new OrderSummaryResponse();
        r.orderNumber = o.getOrderNumber();
        r.status = o.getStatus().name();
        r.customerName = o.getUser().getName();
        r.customerEmail = o.getUser().getEmail();
        r.totalItems = o.getItems().stream().mapToInt(OrderItem::getQuantity).sum();
        r.totalAmount = o.getTotalAmount();
        r.createdAt = o.getCreatedAt();
        return r;
    }

    public String getOrderNumber() { return orderNumber; }
    public String getStatus() { return status; }
    public String getCustomerName() { return customerName; }
    public String getCustomerEmail() { return customerEmail; }
    public int getTotalItems() { return totalItems; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}