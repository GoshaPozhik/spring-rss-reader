package com.example.rssreader.model;

import java.util.List;
import java.util.Objects;

public final class FeedPage {
    private final List<Post> posts;
    private final int currentPage;
    private final int totalPages;
    private final long totalItems;

    public FeedPage(List<Post> posts, int currentPage, int totalPages, long totalItems) {
        this.posts = posts;
        this.currentPage = currentPage;
        this.totalPages = totalPages;
        this.totalItems = totalItems;
    }

    public List<Post> getPosts() {
        return posts;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public long getTotalItems() {
        return totalItems;
    }

    public boolean isHasPrevious() {
        return currentPage > 1;
    }

    public boolean isHasNext() {
        return currentPage < totalPages;
    }

    public int getPreviousPage() {
        return Math.max(1, currentPage - 1);
    }

    public int getNextPage() {
        return Math.min(totalPages, currentPage + 1);
    }

    public List<Post> posts() {
        return posts;
    }

    public int currentPage() {
        return currentPage;
    }

    public int totalPages() {
        return totalPages;
    }

    public long totalItems() {
        return totalItems;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (FeedPage) obj;
        return Objects.equals(this.posts, that.posts) &&
                this.currentPage == that.currentPage &&
                this.totalPages == that.totalPages &&
                this.totalItems == that.totalItems;
    }

    @Override
    public int hashCode() {
        return Objects.hash(posts, currentPage, totalPages, totalItems);
    }

    @Override
    public String toString() {
        return "FeedPage[" +
                "posts=" + posts + ", " +
                "currentPage=" + currentPage + ", " +
                "totalPages=" + totalPages + ", " +
                "totalItems=" + totalItems + ']';
    }

}
