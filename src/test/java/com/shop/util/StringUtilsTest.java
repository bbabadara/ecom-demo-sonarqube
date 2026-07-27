package com.shop.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StringUtilsTest {

    @Test
    void isEmpty_null_shouldReturnTrue() {
        assertTrue(StringUtils.isEmpty(null));
    }

    @Test
    void isEmpty_emptyString_shouldReturnTrue() {
        assertTrue(StringUtils.isEmpty(""));
    }

    @Test
    void isEmpty_blankString_shouldReturnTrue() {
        assertTrue(StringUtils.isEmpty("   "));
    }

    @Test
    void isEmpty_normalString_shouldReturnFalse() {
        assertFalse(StringUtils.isEmpty("hello"));
    }

    @Test
    void isNotEmpty_normalString_shouldReturnTrue() {
        assertTrue(StringUtils.isNotEmpty("hello"));
    }

    @Test
    void isNotEmpty_null_shouldReturnFalse() {
        assertFalse(StringUtils.isNotEmpty(null));
    }

    @Test
    void process_lowercaseShouldWork() {
        assertEquals("hello", StringUtils.process("  Hello  "));
    }

    @Test
    void process_nullShouldReturnEmpty() {
        assertEquals("", StringUtils.process(null));
    }

    @Test
    void sanitize_scriptTag_shouldRemove() {
        String result = StringUtils.sanitize("<script>alert('xss')</script>");
        assertFalse(result.contains("<script>"));
    }

    @Test
    void sanitize_normalText_shouldKeep() {
        assertEquals("Bonjour le monde", StringUtils.sanitize("Bonjour le monde"));
    }

    @Test
    void generateInvoiceNumber_shouldFormatCorrectly() {
        String result = StringUtils.generateInvoiceNumber(2024, 3, 5);
        assertEquals("INV-2024-03-005", result);
    }

    @Test
    void generateOrderNumber_shouldFormatCorrectly() {
        String result = StringUtils.generateOrderNumber(2024, 12, 150);
        assertEquals("ORD-2024-12-150", result);
    }
}
