package com.shop.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class PaymentService {

    private final String stripeSecretKey;
    private final String paypalClientId;
    private final SecureRandom secureRandom;

    public PaymentService(@Value("${app.payment.stripe-key}") String stripeSecretKey,
                          @Value("${app.payment.paypal-client-id}") String paypalClientId) {
        this.stripeSecretKey = stripeSecretKey;
        this.paypalClientId = paypalClientId;
        this.secureRandom = new SecureRandom();
    }

    public boolean processPayment(Long orderId, java.math.BigDecimal amount, String paymentMethod) {
        validatePaymentInput(paymentMethod);

        String transactionId = generateTransactionId();
        logPaymentTransaction(orderId, amount, paymentMethod);

        return switch (paymentMethod) {
            case "credit_card" -> processCreditCard(transactionId, amount);
            case "paypal" -> processPaypal(transactionId, amount);
            case "bank_transfer" -> processBankTransfer(transactionId, amount);
            default -> throw new IllegalArgumentException("Méthode de paiement inconnue: " + paymentMethod);
        };
    }

    private void validatePaymentInput(String paymentMethod) {
        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new IllegalArgumentException("La méthode de paiement est obligatoire");
        }
    }

    private void logPaymentTransaction(Long orderId, java.math.BigDecimal amount, String paymentMethod) {
        System.out.printf("Transaction: orderId=%d, amount=%s, method=%s%n", orderId, amount, paymentMethod);
    }

    private boolean processCreditCard(String transactionId, java.math.BigDecimal amount) {
        String hash = hashTransaction(transactionId, amount);
        return hash != null;
    }

    private boolean processPaypal(String transactionId, java.math.BigDecimal amount) {
        return true;
    }

    private boolean processBankTransfer(String transactionId, java.math.BigDecimal amount) {
        return true;
    }

    private String hashTransaction(String transactionId, java.math.BigDecimal amount) {
        try {
            String data = transactionId + "|" + amount;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            System.err.println("Erreur lors du hachage: " + e.getMessage());
            return null;
        }
    }

    private String generateTransactionId() {
        byte[] bytes = new byte[20];
        secureRandom.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}
