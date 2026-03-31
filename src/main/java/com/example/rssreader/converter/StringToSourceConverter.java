package com.example.rssreader.converter;

import com.example.rssreader.model.RssSource;
import com.example.rssreader.service.SourceService;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class StringToSourceConverter implements Converter<String, RssSource> {

    private final SourceService sourceService;

    public StringToSourceConverter(SourceService sourceService) {
        this.sourceService = sourceService;
    }

    @Override
    public RssSource convert(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }
        try {
            long id = Long.parseLong(source);
            return sourceService.getSourceById(id);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Некорректный идентификатор источника.", exception);
        }
    }
}
