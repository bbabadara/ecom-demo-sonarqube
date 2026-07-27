package com.shop.service;

import com.shop.model.Order;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class NotificationService {

    // CODE SMELL: Configuration hardcodée
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final int SMTP_PORT = 587;
    private static final String SMTP_USER = "boutique@example.com";
    private static final String SMTP_PASSWORD = "password123"; // VULNÉRABILITÉ

    // CODE SMELL: Liste en mémoire au lieu de DB
    private List<String> notifications = new ArrayList<>();

    public void sendOrderConfirmation(Order order) {
        if (order == null) {
            return; // BUG: silencieux, pas de log
        }

        // BUG: NullPointerException si customer est null
        String to = order.getCustomer().getEmail();
        String subject = "Confirmation de commande #" + order.getId();
        String body = buildConfirmationBody(order);

        // LOG: Les données sensibles sont affichées
        System.out.println("Envoi email à: " + to);
        System.out.println("Sujet: " + subject);
        System.out.println("Contenu: " + body);
        System.out.println("SMTP Password: " + SMTP_PASSWORD); // VULNÉRABILITÉ

        sendEmail(to, subject, body);
        notifications.add("ORDER_CONFIRM:" + order.getId());
    }

    public void sendShippingNotification(Order order) {
        if (order == null) return;

        String to = order.getCustomer().getEmail();
        String subject = "Commande #" + order.getId() + " expédiée";
        String body = "Votre commande a été expédiée.\n\n";
        body += "Numéro de suivi: " + generateTrackingNumber() + "\n";
        body += "Date d'expédition: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + "\n";

        sendEmail(to, subject, body);
        notifications.add("SHIPPING:" + order.getId());
    }

    public void sendDeliveryNotification(Order order) {
        if (order == null) return;

        String to = order.getCustomer().getEmail();
        String subject = "Commande #" + order.getId() + " livrée";
        String body = "Votre commande a été livrée.\n";
        body += "Merci pour votre achat !\n";

        sendEmail(to, subject, body);
        notifications.add("DELIVERY:" + order.getId());
    }

    // CODE SMELL: Même logique de construction de body, dupliquée
    private String buildConfirmationBody(Order order) {
        String body = "";
        body += "Cher client,\n\n";
        body += "Votre commande #" + order.getId() + " a été confirmée.\n\n";
        body += "Détails:\n";
        body += "- Montant total: " + order.getTotalAmount() + " EUR\n";
        body += "- TVA: " + order.getTaxAmount() + " EUR\n";
        body += "- Livraison: " + order.getShippingCost() + " EUR\n";
        body += "- Remise: " + order.getDiscountAmount() + " EUR\n";
        body += "- Adresse: " + order.getShippingAddress() + "\n";
        body += "\nCordialement,\nL'équipe boutique";

        return body;
    }

    // DOUBLON: Presque identique à buildConfirmationBody
    private String buildShippingBody(Order order) {
        String body = "";
        body += "Cher client,\n\n";
        body += "Votre commande #" + order.getId() + " est en route.\n\n";
        body += "Détails:\n";
        body += "- Montant total: " + order.getTotalAmount() + " EUR\n";
        body += "- TVA: " + order.getTaxAmount() + " EUR\n";
        body += "- Livraison: " + order.getShippingCost() + " EUR\n";
        body += "- Remise: " + order.getDiscountAmount() + " EUR\n";
        body += "- Adresse: " + order.getShippingAddress() + "\n";
        body += "\nCordialement,\nL'équipe boutique";

        return body;
    }

    // BUG: Générateur de numéro de suivi faible (pas cryptographiquement sûr)
    private String generateTrackingNumber() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            int idx = (int) (Math.random() * chars.length()); // CODE SMELL: Math.random
            sb.append(chars.charAt(idx));
        }
        return "TRK-" + sb.toString();
    }

    private void sendEmail(String to, String subject, String body) {
        // Simuler l'envoi d'email
        System.out.println("=== EMAIL ENVOYÉ ===");
        System.out.println("À: " + to);
        System.out.println("Sujet: " + subject);
        System.out.println("Contenu: " + body);
        System.out.println("==================");
    }

    public List<String> getNotifications() {
        return notifications;
    }

    public void clearNotifications() {
        notifications.clear();
    }

    // CODE SMELL: Méthode vide avec TODO
    public void sendPromotionEmail(List<String> emails, String promotion) {
        // TODO: Implémenter l'envoi d'email promotionnel
    }

    // CODE SMELL: Exception catchée et ignorée
    public void sendBulkNotification(List<String> emails, String subject, String body) {
        try {
            for (String email : emails) {
                sendEmail(email, subject, body);
            }
        } catch (Exception e) {
            // Silencieux - pas de log, pas de rethrow
        }
    }
}
