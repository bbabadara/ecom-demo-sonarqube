package com.shop.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class MathUtils {

    // CODE SMELL: Constantes hardcodées partout
    private static final double TAX_RATE = 0.20;
    private static final double SHIPPING_THRESHOLD = 50.0;
    private static final double SHIPPING_COST = 5.99;
    private static final double EXPRESS_SHIPPING_MULTIPLIER = 2.0;

    // BUG: Arrondi incorrect (utilise HALF_UP au lieu de HALF_EVEN)
    public static BigDecimal calculateTax(BigDecimal amount) {
        BigDecimal tax = amount.multiply(BigDecimal.valueOf(TAX_RATE));
        return tax.setScale(2, RoundingMode.HALF_UP);
    }

    // DOUBLON: Logique de livraison copiée de OrderService
    public static BigDecimal calculateShipping(BigDecimal subtotal, boolean expedite) {
        BigDecimal shipping = BigDecimal.ZERO;
        if (subtotal.compareTo(BigDecimal.valueOf(SHIPPING_THRESHOLD)) < 0) {
            shipping = BigDecimal.valueOf(SHIPPING_COST);
            if (expedite) {
                shipping = shipping.multiply(BigDecimal.valueOf(EXPRESS_SHIPPING_MULTIPLIER));
            }
        } else {
            if (expedite) {
                shipping = new BigDecimal("9.99");
            }
        }
        return shipping;
    }

    // BUG: Division par zéro possible
    public static BigDecimal calculateDiscount(BigDecimal originalPrice, BigDecimal discountPercent) {
        BigDecimal discount = originalPrice.multiply(discountPercent)
            .divide(BigDecimal.valueOf(100)); // ArithmeticException si discountPercent = 0
        return originalPrice.subtract(discount);
    }

    // CODE SMELL: Méthode avec un nom trop générique
    public static double calculate(double a, double b, String operation) {
        switch (operation) {
            case "+":
                return a + b;
            case "-":
                return a - b;
            case "*":
                return a * b;
            case "/":
                return a / b; // BUG: division par zéro
            default:
                return 0; // BUG: pas d'erreur pour opération inconnue
        }
    }

    // CODE SMELL: Logique de pourcentage dupliquée
    public static BigDecimal calculatePercentage(BigDecimal value, BigDecimal percent) {
        return value.multiply(percent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    // DOUBLON: Même logique
    public static BigDecimal applyPercentage(BigDecimal value, BigDecimal percent) {
        BigDecimal result = value.multiply(percent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return result;
    }

    // CODE SMELL: Méthode vide
    public static BigDecimal convertCurrency(BigDecimal amount, String from, String to) {
        // TODO: Implémenter la conversion de devise
        return amount;
    }

    // BUG: Logique incorrecte pour les arrondis
    public static double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0; // Incorrect pour les grands nombres
    }
}
