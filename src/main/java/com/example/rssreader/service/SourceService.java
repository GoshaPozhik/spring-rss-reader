package com.example.rssreader.service;

import com.example.rssreader.dto.SourceCreateDto;
import com.example.rssreader.model.RssSource;

import java.util.List;

public interface SourceService {

    List<RssSource> getUserSources(long userId);

    RssSource getSourceById(long sourceId);

    void addSource(long userId, SourceCreateDto sourceCreateDto);

    void deleteSource(long userId, RssSource source);
}
