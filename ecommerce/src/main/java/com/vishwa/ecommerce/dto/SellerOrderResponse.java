package com.vishwa.ecommerce.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.vishwa.ecommerce.entity.Order;

public class SellerOrderResponse {

    private String orderNumber;
    private String status;
    private LocalDateTime createdAt;
    private String shippingName;
    private String shippingPhone;
    private String shippingAddress;
    private String shippingCity;
    private String shippingPostalCode;
    private List<SellerOrderItemResponse> items;

    private SellerOrderResponse() {
    }

    public static SellerOrderResponse from(Order order, Long sellerId) {
        SellerOrderResponse response = new SellerOrderResponse();
        response.orderNumber = order.getOrderNumber();
        response.status = order.getStatus().name();
        response.createdAt = order.getCreatedAt();
        response.shippingName = order.getShippingName();
        response.shippingPhone = order.getShippingPhone();
        response.shippingAddress = order.getShippingAddress();
        response.shippingCity = order.getShippingCity();
        response.shippingPostalCode = order.getShippingPostalCode();
        response.items = order.getItems().stream()
                .filter(item -> sellerId.equals(item.getSellerIdSnapshot()))
                .map(SellerOrderItemResponse::from)
                .toList();
        return response;
    }

    public String getOrderNumber() { return orderNumber; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getShippingName() { return shippingName; }
    public String getShippingPhone() { return shippingPhone; }
    public String getShippingAddress() { return shippingAddress; }
    public String getShippingCity() { return shippingCity; }
    public String getShippingPostalCode() { return shippingPostalCode; }
    public List<SellerOrderItemResponse> getItems() { return items; }
}