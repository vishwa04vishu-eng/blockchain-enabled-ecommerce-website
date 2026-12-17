package com.vishwa.ecommerce.dto;

import java.math.BigDecimal;

import com.vishwa.ecommerce.entity.CartItem;
import com.vishwa.ecommerce.entity.Product;
import com.vishwa.ecommerce.util.PriceCalculator;

public class CartItemResponse {

    private Long itemId;
    private Long productId;
    private String productName;
    private String imageUrl;
    private BigDecimal unitPrice;
    private int quantity;
    private int availableStock;
    private BigDecimal subtotal;

    private CartItemResponse() {
    }

    public static CartItemResponse from(CartItem item) {
        Product p = item.getProduct();
        CartItemResponse r = new CartItemResponse();
        r.itemId = item.getId();
        r.productId = p.getId();
        r.productName = p.getName();
        r.imageUrl = p.getImageUrl();
        r.unitPrice = p.getPrice();
        r.quantity = item.getQuantity();
        r.availableStock = p.getStockQuantity();
        r.subtotal = PriceCalculator.lineTotal(p.getPrice(), item.getQuantity());
        return r;
    }

    public Long getItemId() { return itemId; }
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getImageUrl() { return imageUrl; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public int getAvailableStock() { return availableStock; }
    public BigDecimal getSubtotal() { return subtotal; }
}