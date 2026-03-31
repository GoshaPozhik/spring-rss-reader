package com.example.rssreader.model;

import java.time.Instant;
import java.util.Objects;

public final class RssSource {
    private final Long id;
    private final Long userId;
    private final String title;
    private final String url;
    private final Instant createdAt;

    public RssSource(Long id, Long userId, String title, String url, Instant createdAt) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.url = url;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getUrl() {
        return url;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Long id() {
        return id;
    }

    public Long userId() {
        return userId;
    }

    public String title() {
        return title;
    }

    public String url() {
        return url;
    }

    public Instant createdAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (RssSource) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.userId, that.userId) &&
                Objects.equals(this.title, that.title) &&
                Objects.equals(this.url, that.url) &&
                Objects.equals(this.createdAt, that.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userId, title, url, createdAt);
    }

    @Override
    public String toString() {
        return "RssSource[" +
                "id=" + id + ", " +
                "userId=" + userId + ", " +
                "title=" + title + ", " +
                "url=" + url + ", " +
                "createdAt=" + createdAt + ']';
    }

}
