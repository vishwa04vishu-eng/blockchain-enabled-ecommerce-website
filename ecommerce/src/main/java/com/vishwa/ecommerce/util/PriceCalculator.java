package com.vishwa.ecommerce.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class PriceCalculator {

    public static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("1000.00");
    public static final BigDecimal SHIPPING_FEE = new BigDecimal("50.00");

    private PriceCalculator() {
    }

    public static BigDecimal lineTotal(BigDecimal unitPrice, int quantity) {
        return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal shippingFee(BigDecimal subtotal) {
        if (subtotal.signum() == 0 || subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return SHIPPING_FEE;
    }

    public static BigDecimal total(BigDecimal subtotal) {
        return subtotal.add(shippingFee(subtotal)).setScale(2, RoundingMode.HALF_UP);
    }
}