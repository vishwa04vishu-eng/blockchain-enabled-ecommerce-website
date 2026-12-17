package com.vishwa.ecommerce.blockchain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.stream.Collectors;

import com.vishwa.ecommerce.entity.Order;
import com.vishwa.ecommerce.entity.OrderItem;

/**
 * Builds the SHA-256 fingerprint of an order.
 *
 * PRIVACY: no customer name, email, phone, address or payment details are used.
 * Seller orders also include the seller id and store-name snapshot.
 * No name, email, phone, address or payment details. Status and timestamps are excluded
 * because they change legitimately (shipping, cancelling).
 *
 * The text format below must NEVER change for existing orders, otherwise old hashes
 * would no longer match. That is why it starts with a version tag ("v1").
 */
public final class OrderHasher {

    private OrderHasher() {
    }

    public static String canonicalString(Order order) {
        boolean hasSellerSnapshot = order.getItems().stream()
            .anyMatch(i -> i.getSellerIdSnapshot() != null);

        // Items are sorted by product id so the order of rows never changes the hash
        String items = order.getItems().stream()
                .sorted(Comparator.comparing((OrderItem i) -> i.getProduct().getId()))
            .map(i -> {
                String item = i.getProduct().getId() + ":" + i.getQuantity()
                    + ":" + money(i.getUnitPrice()) + ":" + money(i.getLineTotal());
                if (!hasSellerSnapshot) {
                return item;
                }
                String storeName = i.getSellerStoreNameSnapshot() == null
                    ? "" : Base64.getUrlEncoder().withoutPadding().encodeToString(
                        i.getSellerStoreNameSnapshot().getBytes(StandardCharsets.UTF_8));
                return item + ":" + (i.getSellerIdSnapshot() == null ? "-" : i.getSellerIdSnapshot())
                    + ":" + storeName;
            })
                .collect(Collectors.joining(","));

        return (hasSellerSnapshot ? "v2|" : "v1|") + order.getOrderNumber()
                + "|" + order.getPaymentMethod().name()
                + "|" + money(order.getSubtotal())
                + "|" + money(order.getShippingFee())
                + "|" + money(order.getTotalAmount())
                + "|" + items;
    }

    // Returns 64 hex characters (32 bytes)
    public static String hash(Order order) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(canonicalString(order).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    // Always 2 decimals, so 2499 and 2499.00 give the same text
    private static String money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}