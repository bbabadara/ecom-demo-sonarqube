package com.shop.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MathUtilsTest {

    @Test
    void calculateTax_shouldReturn20Percent() {
        BigDecimal result = MathUtils.calculateTax(new BigDecimal("100"));
        assertEquals(new BigDecimal("20.00"), result);
    }

    @Test
    void calculateTax_smallAmount() {
        BigDecimal result = MathUtils.calculateTax(new BigDecimal("10.50"));
        assertEquals(new BigDecimal("2.10"), result);
    }

    @Test
    void calculateShipping_belowThreshold_shouldCharge() {
        BigDecimal result = MathUtils.calculateShipping(new BigDecimal("30"), false);
        assertEquals(new BigDecimal("5.99"), result);
    }

    @Test
    void calculateShipping_aboveThreshold_shouldBeFree() {
        BigDecimal result = MathUtils.calculateShipping(new BigDecimal("60"), false);
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void calculateShipping_expediteAboveThreshold() {
        BigDecimal result = MathUtils.calculateShipping(new BigDecimal("60"), true);
        assertEquals(new BigDecimal("9.99"), result);
    }

    @Test
    void applyPercentage_shouldCalculateCorrectly() {
        BigDecimal result = MathUtils.calculatePercentage(new BigDecimal("200"), new BigDecimal("15"));
        assertEquals(new BigDecimal("30.00"), result);
    }
}
