package com.example.rssreader.repository;

import com.example.rssreader.model.RssSource;

import java.util.List;
import java.util.Optional;

public interface SourceRepository {

    List<RssSource> findByUserId(long userId);

    Optional<RssSource> findById(long id);

    void save(RssSource source);

    void deleteById(long id);
}
