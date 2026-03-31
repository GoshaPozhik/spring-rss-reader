package com.example.rssreader.model;

import java.time.Instant;
import java.util.Objects;

public final class ParsedPost {
    private final String entryKey;
    private final String title;
    private final String description;
    private final String link;
    private final Instant publishedAt;

    public ParsedPost(String entryKey, String title, String description, String link, Instant publishedAt) {
        this.entryKey = entryKey;
        this.title = title;
        this.description = description;
        this.link = link;
        this.publishedAt = publishedAt;
    }

    public String getEntryKey() {
        return entryKey;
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

    public String entryKey() {
        return entryKey;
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
        var that = (ParsedPost) obj;
        return Objects.equals(this.entryKey, that.entryKey) &&
                Objects.equals(this.title, that.title) &&
                Objects.equals(this.description, that.description) &&
                Objects.equals(this.link, that.link) &&
                Objects.equals(this.publishedAt, that.publishedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(entryKey, title, description, link, publishedAt);
    }

    @Override
    public String toString() {
        return "ParsedPost[" +
                "entryKey=" + entryKey + ", " +
                "title=" + title + ", " +
                "description=" + description + ", " +
                "link=" + link + ", " +
                "publishedAt=" + publishedAt + ']';
    }

}
