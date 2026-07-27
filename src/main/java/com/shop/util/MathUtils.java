package com.shop.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class MathUtils {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.20");
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("50");
    private static final BigDecimal STANDARD_SHIPPING = new BigDecimal("5.99");
    private static final BigDecimal EXPRESS_SHIPPING = new BigDecimal("9.99");

    public static BigDecimal calculateTax(BigDecimal amount) {
        return amount.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_EVEN);
    }

    public static BigDecimal calculateShipping(BigDecimal subtotal, boolean expedite) {
        if (subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
            return expedite ? EXPRESS_SHIPPING : BigDecimal.ZERO;
        }
        return expedite ? STANDARD_SHIPPING.multiply(new BigDecimal("2")) : STANDARD_SHIPPING;
    }

    public static BigDecimal calculateDiscount(BigDecimal originalPrice, BigDecimal discountPercent) {
        if (discountPercent.compareTo(BigDecimal.ZERO) == 0) {
            return originalPrice;
        }
        BigDecimal discount = originalPrice.multiply(discountPercent)
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return originalPrice.subtract(discount);
    }

    public static BigDecimal calculatePercentage(BigDecimal value, BigDecimal percent) {
        return value.multiply(percent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
