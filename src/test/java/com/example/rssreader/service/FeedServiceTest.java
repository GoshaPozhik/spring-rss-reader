package com.example.rssreader.service;

import com.example.rssreader.exception.FeedReadException;
import com.example.rssreader.model.FeedPage;
import com.example.rssreader.model.ParsedPost;
import com.example.rssreader.model.Post;
import com.example.rssreader.model.RssSource;
import com.example.rssreader.repository.PostRepository;
import com.example.rssreader.repository.SourceRepository;
import com.example.rssreader.service.impl.FeedServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeedServiceTest {

    @Mock
    private SourceRepository sourceRepository;

    @Mock
    private PostRepository postRepository;

    @Mock
    private RssParserService rssParserService;

    private FeedService feedService;

    @BeforeEach
    void setUp() {
        feedService = new FeedServiceImpl(sourceRepository, postRepository, rssParserService, 10);
    }

    @Test
    void getFeedPageRefreshesSourcesAndReturnsPage() {
        RssSource source = new RssSource(5L, 1L, "Habr", "https://example.com/rss", Instant.now());
        ParsedPost parsedPost = new ParsedPost("entry-key", "News", "Desc", "https://example.com/post", Instant.now());
        Post post = new Post(10L, 5L, "Habr", "News", "Desc", "https://example.com/post", Instant.now());

        when(sourceRepository.findByUserId(1L)).thenReturn(List.of(source));
        when(rssParserService.read(source.getUrl())).thenReturn(List.of(parsedPost));
        when(postRepository.countByUserId(1L)).thenReturn(1L);
        when(postRepository.findPageByUserId(1L, 0, 10)).thenReturn(List.of(post));

        FeedPage page = feedService.getFeedPage(1L, 1);

        verify(postRepository).saveNewPosts(eq(5L), anyList());
        assertEquals(1, page.getCurrentPage());
        assertEquals(1, page.getTotalPages());
        assertEquals(1, page.getPosts().size());
    }

    @Test
    void getFeedPageIgnoresBrokenSourceAndStillReturnsSavedPosts() {
        RssSource source = new RssSource(5L, 1L, "Broken", "https://broken.example.com/rss", Instant.now());
        Post post = new Post(10L, 5L, "Broken", "Saved", null, null, Instant.now());

        when(sourceRepository.findByUserId(1L)).thenReturn(List.of(source));
        doThrow(new FeedReadException("Cannot read")).when(rssParserService).read(source.getUrl());
        when(postRepository.countByUserId(1L)).thenReturn(1L);
        when(postRepository.findPageByUserId(1L, 0, 10)).thenReturn(List.of(post));

        FeedPage page = feedService.getFeedPage(1L, 1);

        assertEquals(1, page.getPosts().size());
        assertFalse(page.isHasNext());
    }
}
