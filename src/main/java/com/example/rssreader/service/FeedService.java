package com.example.rssreader.service;

import com.example.rssreader.model.FeedPage;
import com.example.rssreader.model.Post;

public interface FeedService {

    FeedPage getFeedPage(long userId, int requestedPage);

    Post getPost(long userId, long postId);
}
