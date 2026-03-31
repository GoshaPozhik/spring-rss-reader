package com.example.rssreader.formatter;

import org.springframework.format.Formatter;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Component
public class PostDateFormatter implements Formatter<Instant> {

    private static final String PATTERN = "dd.MM.yyyy HH:mm";

    @Override
    public Instant parse(String text, Locale locale) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(PATTERN, locale);
        return LocalDateTime.parse(text, formatter)
                .atZone(ZoneId.systemDefault())
                .toInstant();
    }

    @Override
    public String print(Instant object, Locale locale) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(PATTERN, locale)
                .withZone(ZoneId.systemDefault());
        return formatter.format(object);
    }
}
