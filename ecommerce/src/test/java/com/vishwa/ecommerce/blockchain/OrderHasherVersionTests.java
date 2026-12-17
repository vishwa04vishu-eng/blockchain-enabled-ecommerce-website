package com.vishwa.ecommerce.blockchain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.vishwa.ecommerce.entity.Order;
import com.vishwa.ecommerce.entity.OrderItem;
import com.vishwa.ecommerce.entity.PaymentMethod;
import com.vishwa.ecommerce.entity.Product;

class OrderHasherVersionTests {

    @Test
    void keepsLegacyOrdersOnTheV1CanonicalFormat() {
        Order order = orderWithItem(null, null);

        assertEquals("v1|ORD-LEGACY|COD|20.00|0.00|20.00|null:2:10.00:20.00",
                OrderHasher.canonicalString(order));
    }

    @Test
    void includesSellerSnapshotInV2CanonicalFormat() {
        Order order = orderWithItem(42L, "Audio & Sound");

        assertEquals("v2|ORD-SELLER|COD|20.00|0.00|20.00|null:2:10.00:20.00:42:QXVkaW8gJiBTb3VuZA",
                OrderHasher.canonicalString(order));
    }

    private Order orderWithItem(Long sellerId, String storeName) {
        Order order = new Order();
        order.setOrderNumber(sellerId == null ? "ORD-LEGACY" : "ORD-SELLER");
        order.setPaymentMethod(PaymentMethod.COD);
        order.setSubtotal(new BigDecimal("20.00"));
        order.setShippingFee(new BigDecimal("0.00"));
        order.setTotalAmount(new BigDecimal("20.00"));
        order.addItem(new OrderItem(new Product(), "Test item", new BigDecimal("10.00"),
                2, new BigDecimal("20.00"), sellerId, storeName));
        return order;
    }
}