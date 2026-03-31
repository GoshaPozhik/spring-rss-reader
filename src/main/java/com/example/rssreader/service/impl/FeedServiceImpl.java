package com.example.rssreader.service.impl;

import com.example.rssreader.exception.FeedReadException;
import com.example.rssreader.exception.ResourceNotFoundException;
import com.example.rssreader.model.FeedPage;
import com.example.rssreader.model.Post;
import com.example.rssreader.model.RssSource;
import com.example.rssreader.repository.PostRepository;
import com.example.rssreader.repository.SourceRepository;
import com.example.rssreader.service.FeedService;
import com.example.rssreader.service.RssParserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeedServiceImpl implements FeedService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FeedServiceImpl.class);

    private final SourceRepository sourceRepository;
    private final PostRepository postRepository;
    private final RssParserService rssParserService;
    private final int pageSize;

    public FeedServiceImpl(
            SourceRepository sourceRepository,
            PostRepository postRepository,
            RssParserService rssParserService,
            @Value("${app.feed.page-size:10}") int pageSize
    ) {
        this.sourceRepository = sourceRepository;
        this.postRepository = postRepository;
        this.rssParserService = rssParserService;
        this.pageSize = pageSize;
    }

    @Override
    public FeedPage getFeedPage(long userId, int requestedPage) {
        refreshSources(userId);

        long totalItems = postRepository.countByUserId(userId);
        int totalPages = totalItems == 0 ? 1 : (int) Math.ceil((double) totalItems / pageSize);
        int currentPage = Math.max(1, Math.min(requestedPage, totalPages));
        int offset = (currentPage - 1) * pageSize;

        List<Post> posts = postRepository.findPageByUserId(userId, offset, pageSize);
        return new FeedPage(posts, currentPage, totalPages, totalItems);
    }

    @Override
    public Post getPost(long userId, long postId) {
        return postRepository.findByIdAndUserId(postId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пост не найден."));
    }

    private void refreshSources(long userId) {
        for (RssSource source : sourceRepository.findByUserId(userId)) {
            try {
                postRepository.saveNewPosts(source.getId(), rssParserService.read(source.getUrl()));
            } catch (FeedReadException exception) {
                LOGGER.warn("Cannot refresh source {} for user {}: {}", source.getUrl(), userId, exception.getMessage());
            }
        }
    }
}
