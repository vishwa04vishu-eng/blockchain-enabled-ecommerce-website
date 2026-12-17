package com.vishwa.ecommerce.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import com.vishwa.ecommerce.entity.Cart;
import com.vishwa.ecommerce.util.PriceCalculator;

public class CartResponse {

    private Long cartId;
    private List<CartItemResponse> items;
    private int totalItems;
    private BigDecimal subtotal;
    private BigDecimal shippingFee;
    private BigDecimal total;

    private CartResponse() {
    }

    public static CartResponse from(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream()
                .map(CartItemResponse::from)
                .toList();
        return build(cart.getId(), items);
    }

    // A user who has never added anything has no cart row yet
    public static CartResponse empty() {
        return build(null, List.of());
    }

    private static CartResponse build(Long cartId, List<CartItemResponse> items) {
        BigDecimal subtotal = items.stream()
                .map(CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        CartResponse r = new CartResponse();
        r.cartId = cartId;
        r.items = items;
        r.totalItems = items.stream().mapToInt(CartItemResponse::getQuantity).sum();
        r.subtotal = subtotal;
        r.shippingFee = PriceCalculator.shippingFee(subtotal);
        r.total = PriceCalculator.total(subtotal);
        return r;
    }

    public Long getCartId() { return cartId; }
    public List<CartItemResponse> getItems() { return items; }
    public int getTotalItems() { return totalItems; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getShippingFee() { return shippingFee; }
    public BigDecimal getTotal() { return total; }
}