package com.example.rssreader.repository;

import com.example.rssreader.model.ParsedPost;
import com.example.rssreader.model.Post;

import java.util.List;
import java.util.Optional;

public interface PostRepository {

    void saveNewPosts(long sourceId, List<ParsedPost> posts);

    List<Post> findPageByUserId(long userId, int offset, int limit);

    long countByUserId(long userId);

    Optional<Post> findByIdAndUserId(long postId, long userId);
}
