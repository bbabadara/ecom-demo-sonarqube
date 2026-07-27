package com.shop.util;

import java.text.SimpleDateFormat;
import java.util.Date;

public class StringUtils {

    // DOUBLON: Formatage de date dupliqué dans 3 méthodes
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy");
    private static final SimpleDateFormat DATETIME_FORMAT = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

    // CODE SMELL: SimpleDateFormat n'est pas thread-safe
    public static String formatDate(Date date) {
        if (date == null) return "";
        return DATE_FORMAT.format(date);
    }

    public static String formatDateTime(Date date) {
        if (date == null) return "";
        return DATETIME_FORMAT.format(date);
    }

    // CODE SMELL: Méthode copiée-collée deformatDate
    public String formatDateFR(Date date) {
        if (date == null) {
            return "";
        }
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
        return format.format(date);
    }

    // DOUBLON: Même logique, format différent
    public String formatDateEN(Date date) {
        if (date == null) {
            return "";
        }
        SimpleDateFormat format = new SimpleDateFormat("MM/dd/yyyy");
        return format.format(date);
    }

    // CODE SMELL: Validation copiée-collée
    public static boolean isEmpty(String str) {
        if (str == null) return true;
        if (str.isEmpty()) return true;
        if (str.isBlank()) return true;
        return false;
    }

    // DOUBLON: Même logique de vérification
    public static boolean isNotEmpty(String str) {
        if (str == null) {
            return false;
        }
        if (str.isEmpty()) {
            return false;
        }
        if (str.isBlank()) {
            return false;
        }
        return true;
    }

    // CODE SMELL: Méthode avec un nom générique
    public static String process(String input) {
        if (input == null) return "";
        return input.trim().toLowerCase();
    }

    // CODE SMELL: Méthode avec un nom générique
    public static String process2(String input) {
        if (input == null) return "";
        return input.trim().toUpperCase();
    }

    // CODE SMELL: Logique métier mélangée
    public static String sanitize(String input) {
        if (input == null) return "";
        // VULNÉRABILITÉ: Sanitization incomplète
        return input.replace("<script>", "")
                    .replace("</script>", "")
                    .replace("javascript:", "")
                    .replace("onerror=", "")
                    .replace("onload=", "");
        // Ne gère pas les encodages, les variantes de casse, etc.
    }

    // CODE SMELL: Méthode trop longue
    public static String generateInvoiceNumber(int year, int month, int sequence) {
        String invoiceNumber = "";
        invoiceNumber += "INV-";
        invoiceNumber += String.valueOf(year);
        invoiceNumber += "-";
        if (month < 10) {
            invoiceNumber += "0";
        }
        invoiceNumber += String.valueOf(month);
        invoiceNumber += "-";
        if (sequence < 10) {
            invoiceNumber += "00";
        } else if (sequence < 100) {
            invoiceNumber += "0";
        }
        invoiceNumber += String.valueOf(sequence);
        return invoiceNumber;
    }

    // CODE SMELL: Méthode duplicée
    public static String generateOrderNumber(int year, int month, int sequence) {
        String orderNumber = "";
        orderNumber += "ORD-";
        orderNumber += String.valueOf(year);
        orderNumber += "-";
        if (month < 10) {
            orderNumber += "0";
        }
        orderNumber += String.valueOf(month);
        orderNumber += "-";
        if (sequence < 10) {
            orderNumber += "00";
        } else if (sequence < 100) {
            orderNumber += "0";
        }
        orderNumber += String.valueOf(sequence);
        return orderNumber;
    }

    // CODE SMELL: Commentaire TODO non traité
    // TODO: Refactorer cette classe pour extraire les méthodes de formatage
    // TODO: Utiliser DateTimeFormatter au lieu de SimpleDateFormat
    // TODO: Ajouter les tests unitaires
}
