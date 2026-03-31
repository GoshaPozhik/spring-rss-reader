package com.example.rssreader.model;

import java.time.Instant;
import java.util.Objects;

public final class Post {
    private final Long id;
    private final Long sourceId;
    private final String sourceTitle;
    private final String title;
    private final String description;
    private final String link;
    private final Instant publishedAt;

    public Post(Long id, Long sourceId, String sourceTitle, String title, String description, String link,
                Instant publishedAt) {
        this.id = id;
        this.sourceId = sourceId;
        this.sourceTitle = sourceTitle;
        this.title = title;
        this.description = description;
        this.link = link;
        this.publishedAt = publishedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getSourceId() {
        return sourceId;
    }

    public String getSourceTitle() {
        return sourceTitle;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getLink() {
        return link;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public Long id() {
        return id;
    }

    public Long sourceId() {
        return sourceId;
    }

    public String sourceTitle() {
        return sourceTitle;
    }

    public String title() {
        return title;
    }

    public String description() {
        return description;
    }

    public String link() {
        return link;
    }

    public Instant publishedAt() {
        return publishedAt;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (Post) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.sourceId, that.sourceId) &&
                Objects.equals(this.sourceTitle, that.sourceTitle) &&
                Objects.equals(this.title, that.title) &&
                Objects.equals(this.description, that.description) &&
                Objects.equals(this.link, that.link) &&
                Objects.equals(this.publishedAt, that.publishedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, sourceId, sourceTitle, title, description, link, publishedAt);
    }

    @Override
    public String toString() {
        return "Post[" +
                "id=" + id + ", " +
                "sourceId=" + sourceId + ", " +
                "sourceTitle=" + sourceTitle + ", " +
                "title=" + title + ", " +
                "description=" + description + ", " +
                "link=" + link + ", " +
                "publishedAt=" + publishedAt + ']';
    }

}
