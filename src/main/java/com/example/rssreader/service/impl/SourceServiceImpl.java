package com.example.rssreader.service.impl;

import com.example.rssreader.dto.SourceCreateDto;
import com.example.rssreader.exception.DuplicateResourceException;
import com.example.rssreader.exception.ResourceNotFoundException;
import com.example.rssreader.model.RssSource;
import com.example.rssreader.repository.SourceRepository;
import com.example.rssreader.service.SourceService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class SourceServiceImpl implements SourceService {

    private final SourceRepository sourceRepository;

    public SourceServiceImpl(SourceRepository sourceRepository) {
        this.sourceRepository = sourceRepository;
    }

    @Override
    public List<RssSource> getUserSources(long userId) {
        return sourceRepository.findByUserId(userId);
    }

    @Override
    public RssSource getSourceById(long sourceId) {
        return sourceRepository.findById(sourceId)
                .orElseThrow(() -> new ResourceNotFoundException("Источник не найден."));
    }

    @Override
    @Transactional
    public void addSource(long userId, SourceCreateDto sourceCreateDto) {
        RssSource source = new RssSource(
                null,
                userId,
                sourceCreateDto.getTitle().trim(),
                sourceCreateDto.getUrl().trim(),
                Instant.now()
        );

        try {
            sourceRepository.save(source);
        } catch (DuplicateKeyException exception) {
            throw new DuplicateResourceException("Этот RSS-источник уже добавлен.");
        }
    }

    @Override
    @Transactional
    public void deleteSource(long userId, RssSource source) {
        if (!source.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Источник не найден.");
        }
        sourceRepository.deleteById(source.getId());
    }
}
