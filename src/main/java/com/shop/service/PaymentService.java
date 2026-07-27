package com.shop.service;

import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class PaymentService {

    // VULNÉRABILITÉ: Clés API hardcodées
    private static final String STRIPE_SECRET_KEY = "sk_live_4eC39HqLyjWDarjtT1zdp7dc";
    private static final String PAYPAL_CLIENT_ID = "AeA8Qe3vQn5dLfRfJWlYj7qB3vX1aN9mR4sT6wK8pL2mN5oQ7rS9uV1xZ3";
    private static final String MERCHANT_PASSWORD = "super_secret_123";

    // VULNÉRABILITÉ: MD5 pour le hashing (CWE-327)
    private String hashData(String data) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5"); // Algorithme faible
            byte[] digest = md.digest(data.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace(); // CODE SMELL: printStackTrace
            return null;
        }
    }

    // VULNÉRABILITÉ: Encryption avec clé hardcodée (CWE-321)
    private String encrypt(String data) {
        try {
            // Clé de 8 bytes pour DES (très faible)
            byte[] keyBytes = "12345678".getBytes();
            javax.crypto.SecretKey key = new javax.crypto.spec.SecretKeySpec(keyBytes, "DES");
            Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding"); // ECB est faible
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] encrypted = cipher.doFinal(data.getBytes());
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            e.printStackTrace();
            return data; // BUG: retourne les données en clair en cas d'erreur
        }
    }

    // VULNÉRABILITÉ: Les détails de paiement sont loggés en clair
    public boolean processPayment(Long orderId, java.math.BigDecimal amount, String paymentMethod) {
        // LOG: Les données sensibles sont loggées
        System.out.println("=== PAIEMENT ===");
        System.out.println("Commande: " + orderId);
        System.out.println("Montant: " + amount);
        System.out.println("Méthode: " + paymentMethod);
        System.out.println("Stripe Key: " + STRIPE_SECRET_KEY); // VULNÉRABILITÉ
        System.out.println("Merchant Password: " + MERCHANT_PASSWORD); // VULNÉRABILITÉ

        // Simuler un traitement
        String transactionId = generateTransactionId();
        String hashedData = hashData(transactionId + amount + paymentMethod);

        // CODE SMELL: Logique de validation dans le service de paiement
        if (paymentMethod == null || paymentMethod.isEmpty()) {
            return false;
        }

        if (paymentMethod.equals("credit_card")) {
            // VULNÉRABILITÉ: Pas de validation du numéro de carte
            return processCreditCard(transactionId, amount);
        } else if (paymentMethod.equals("paypal")) {
            return processPaypal(transactionId, amount);
        } else if (paymentMethod.equals("bank_transfer")) {
            return processBankTransfer(transactionId, amount);
        } else {
            // BUG: Exception non gérée
            throw new RuntimeException("Méthode de paiement inconnue: " + paymentMethod);
        }
    }

    private boolean processCreditCard(String transactionId, java.math.BigDecimal amount) {
        // VULNÉRABILITÉ: Pas de validation du numéro de carte
        // VULNÉRABILITÉ: Pas de tokenisation
        String encrypted = encrypt(transactionId + "|" + amount);
        // Simuler un appel API
        return true;
    }

    private boolean processPaypal(String transactionId, java.math.BigDecimal amount) {
        // Simuler un appel PayPal
        return true;
    }

    private boolean processBankTransfer(String transactionId, java.math.BigDecimal amount) {
        // Simuler un virement
        return true;
    }

    // CODE SMELL: Méthode utilitaire dans un service métier
    private String generateTransactionId() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        Random random = new Random(); // CODE SMELL: Random au lieu de SecureRandom
        for (int i = 0; i < 20; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    // CODE SMELL: Map de stockage en dur (devrait être en DB)
    private Map<String, java.math.BigDecimal> transactionHistory = new HashMap<>();

    public void recordTransaction(String transactionId, java.math.BigDecimal amount) {
        transactionHistory.put(transactionId, amount);
        // VULNÉRABILITÉ: Les transactions sont stockées en mémoire (pas persistant)
        // et accessibles sans authentification
    }

    public java.math.BigDecimal getTransactionAmount(String transactionId) {
        return transactionHistory.get(transactionId);
    }

    // CODE SMELL: Méthode non utilisée
    public String refundTransaction(String transactionId) {
        // TODO: Implémenter le remboursement
        return "REFUND-" + transactionId;
    }
}
