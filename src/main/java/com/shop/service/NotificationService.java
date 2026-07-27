package com.shop.service;

import com.shop.model.Order;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

@Service
public class NotificationService {

    private final List<String> notifications = new ArrayList<>();
    private final SecureRandom secureRandom = new SecureRandom();

    public void sendOrderConfirmation(Order order) {
        validateOrder(order);
        String to = order.getCustomer().getEmail();
        String subject = "Confirmation de commande #" + order.getId();
        String body = buildOrderBody(order, "confirmée");

        sendEmail(to, subject, body);
        notifications.add("ORDER_CONFIRM:" + order.getId());
    }

    public void sendShippingNotification(Order order) {
        validateOrder(order);
        String to = order.getCustomer().getEmail();
        String subject = "Commande #" + order.getId() + " expédiée";
        String body = buildShippingBody(order);

        sendEmail(to, subject, body);
        notifications.add("SHIPPING:" + order.getId());
    }

    public void sendDeliveryNotification(Order order) {
        validateOrder(order);
        String to = order.getCustomer().getEmail();
        String subject = "Commande #" + order.getId() + " livrée";
        String body = "Votre commande a été livrée.\nMerci pour votre achat !";

        sendEmail(to, subject, body);
        notifications.add("DELIVERY:" + order.getId());
    }

    private void validateOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("La commande ne peut pas être null");
        }
        if (order.getCustomer() == null) {
            throw new IllegalArgumentException("Le client de la commande ne peut pas être null");
        }
    }

    private String buildOrderBody(Order order, String status) {
        return String.format(
            "Cher client,%n%n" +
            "Votre commande #%d a été %s.%n%n" +
            "Détails:%n" +
            "- Montant total: %s EUR%n" +
            "- TVA: %s EUR%n" +
            "- Livraison: %s EUR%n" +
            "- Remise: %s EUR%n" +
            "- Adresse: %s%n%n" +
            "Cordialement,%nL'équipe boutique",
            order.getId(), status,
            order.getTotalAmount(), order.getTaxAmount(),
            order.getShippingCost(), order.getDiscountAmount(),
            order.getShippingAddress()
        );
    }

    private String buildShippingBody(Order order) {
        String trackingNumber = generateTrackingNumber();
        String shipDate = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        return String.format(
            "Cher client,%n%n" +
            "Votre commande #%d est en route.%n%n" +
            "Numéro de suivi: %s%n" +
            "Date d'expédition: %s",
            order.getId(), trackingNumber, shipDate
        );
    }

    private String generateTrackingNumber() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder("TRK-");
        for (int i = 0; i < 12; i++) {
            sb.append(chars.charAt(secureRandom.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private void sendEmail(String to, String subject, String body) {
        System.out.printf("Email envoyé à: %s | Sujet: %s%n", to, subject);
    }

    public List<String> getNotifications() {
        return List.copyOf(notifications);
    }

    public void clearNotifications() {
        notifications.clear();
    }
}
