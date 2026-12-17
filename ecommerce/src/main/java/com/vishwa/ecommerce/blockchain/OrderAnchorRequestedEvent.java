package com.vishwa.ecommerce.blockchain;

// "Please send this order's hash to the blockchain" (published during checkout)
public record OrderAnchorRequestedEvent(String orderNumber) {
}