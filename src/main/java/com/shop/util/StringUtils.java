package com.shop.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class StringUtils {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static String formatDate(LocalDate date) {
        if (date == null) return "";
        return date.format(DATE_FORMATTER);
    }

    public static boolean isEmpty(String str) {
        return str == null || str.isBlank();
    }

    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }

    public static String sanitize(String input) {
        if (input == null) return "";
        return input.replace("<script>", "")
                    .replace("</script>", "")
                    .replace("javascript:", "")
                    .replace("onerror=", "")
                    .replace("onload=", "");
    }

    public static String generateSequenceNumber(String prefix, int year, int month, int sequence) {
        return String.format("%s-%d-%02d-%03d", prefix, year, month, sequence);
    }
}
