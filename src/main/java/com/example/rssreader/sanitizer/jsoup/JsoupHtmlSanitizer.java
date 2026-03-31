package com.example.rssreader.sanitizer.jsoup;

import com.example.rssreader.sanitizer.HtmlSanitizer;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Component;

@Component("htmlSanitizer")
public class JsoupHtmlSanitizer implements HtmlSanitizer {

    private static final Safelist SAFE_LIST = Safelist.relaxed()
            .addAttributes("a", "target", "rel")
            .addProtocols("a", "href", "http", "https")
            .addProtocols("img", "src", "http", "https");

    private final Document.OutputSettings outputSettings = new Document.OutputSettings().prettyPrint(false);

    @Override
    public String sanitize(String rawHtml) {
        if (rawHtml == null || rawHtml.isBlank()) {
            return null;
        }

        String sanitized = Jsoup.clean(rawHtml, "", SAFE_LIST, outputSettings);
        return sanitized.isBlank() ? null : sanitized;
    }
}
