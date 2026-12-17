package com.vishwa.ecommerce.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.vishwa.ecommerce.entity.Order;
import com.vishwa.ecommerce.entity.OrderStatus;

public class OrderResponse {

    private String orderNumber;
    private String status;
    private String paymentMethod;
    private String customerName;
    private String customerEmail;
    private String shippingName;
    private String shippingPhone;
    private String shippingAddress;
    private String shippingCity;
    private String shippingPostalCode;
    private List<OrderItemResponse> items;
    private int totalItems;
    private BigDecimal subtotal;
    private BigDecimal shippingFee;
    private BigDecimal totalAmount;
    private boolean cancellable;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private OrderResponse() {
    }

    // Call inside a @Transactional method: user and items are lazy
    public static OrderResponse from(Order o) {
        OrderResponse r = new OrderResponse();
        r.orderNumber = o.getOrderNumber();
        r.status = o.getStatus().name();
        r.paymentMethod = o.getPaymentMethod().name();
        r.customerName = o.getUser().getName();
        r.customerEmail = o.getUser().getEmail();
        r.shippingName = o.getShippingName();
        r.shippingPhone = o.getShippingPhone();
        r.shippingAddress = o.getShippingAddress();
        r.shippingCity = o.getShippingCity();
        r.shippingPostalCode = o.getShippingPostalCode();
        r.items = o.getItems().stream().map(OrderItemResponse::from).toList();
        r.totalItems = r.items.stream().mapToInt(OrderItemResponse::getQuantity).sum();
        r.subtotal = o.getSubtotal();
        r.shippingFee = o.getShippingFee();
        r.totalAmount = o.getTotalAmount();
        r.cancellable = o.getStatus() == OrderStatus.CONFIRMED;
        r.createdAt = o.getCreatedAt();
        r.updatedAt = o.getUpdatedAt();
        return r;
    }

    public String getOrderNumber() { return orderNumber; }
    public String getStatus() { return status; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getCustomerName() { return customerName; }
    public String getCustomerEmail() { return customerEmail; }
    public String getShippingName() { return shippingName; }
    public String getShippingPhone() { return shippingPhone; }
    public String getShippingAddress() { return shippingAddress; }
    public String getShippingCity() { return shippingCity; }
    public String getShippingPostalCode() { return shippingPostalCode; }
    public List<OrderItemResponse> getItems() { return items; }
    public int getTotalItems() { return totalItems; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getShippingFee() { return shippingFee; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public boolean isCancellable() { return cancellable; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}