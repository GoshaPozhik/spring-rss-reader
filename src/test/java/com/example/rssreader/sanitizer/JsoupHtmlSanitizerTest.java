package com.example.rssreader.sanitizer;

import com.example.rssreader.sanitizer.jsoup.JsoupHtmlSanitizer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsoupHtmlSanitizerTest {

    private final HtmlSanitizer htmlSanitizer = new JsoupHtmlSanitizer();

    @Test
    void sanitizeKeepsSafeMarkupAndRemovesScripts() {
        String rawHtml = "<p>Hello <strong>world</strong></p><script>alert(1)</script>";

        String sanitized = htmlSanitizer.sanitize(rawHtml);

        assertTrue(sanitized.contains("<p>Hello <strong>world</strong></p>"));
        assertFalse(sanitized.contains("<script>"));
    }

    @Test
    void sanitizeReturnsNullForBlankValue() {
        assertNull(htmlSanitizer.sanitize("   "));
    }
}
