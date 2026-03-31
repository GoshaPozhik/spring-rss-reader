package com.example.rssreader.validation.impl;

import com.example.rssreader.service.RssParserService;
import com.example.rssreader.validation.ValidRss;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;

@Component
public class RssValidator implements ConstraintValidator<ValidRss, String> {

    private final RssParserService rssParserService;

    public RssValidator(RssParserService rssParserService) {
        this.rssParserService = rssParserService;
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        return rssParserService.isReadable(value);
    }
}
