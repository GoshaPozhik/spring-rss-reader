package com.example.rssreader.service.impl;

import com.example.rssreader.exception.FeedReadException;
import com.example.rssreader.model.ParsedPost;
import com.example.rssreader.util.HashUtils;
import com.example.rssreader.service.RssParserService;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.FeedException;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLConnection;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
@SuppressWarnings("deprecation")
public class RomeRssParserService implements RssParserService {

    private final int connectTimeoutMs;
    private final int readTimeoutMs;

    public RomeRssParserService(
            @Value("${app.rss.connect-timeout-ms:5000}") int connectTimeoutMs,
            @Value("${app.rss.read-timeout-ms:7000}") int readTimeoutMs
    ) {
        this.connectTimeoutMs = connectTimeoutMs;
        this.readTimeoutMs = readTimeoutMs;
    }

    @Override
    public boolean isReadable(String url) {
        try {
            read(url);
            return true;
        } catch (FeedReadException exception) {
            return false;
        }
    }

    @Override
    public List<ParsedPost> read(String url) {
        try {
            URLConnection connection = URI.create(url.trim()).toURL().openConnection();
            connection.setConnectTimeout(connectTimeoutMs);
            connection.setReadTimeout(readTimeoutMs);

            if (connection instanceof HttpURLConnection httpConnection) {
                httpConnection.setInstanceFollowRedirects(true);
                httpConnection.setRequestMethod("GET");
                httpConnection.setRequestProperty("User-Agent", "Spring RSS Reader");
            }

            try (XmlReader xmlReader = new XmlReader(connection)) {
                Instant fetchedAt = Instant.now();
                SyndFeed feed = new SyndFeedInput().build(xmlReader);
                return feed.getEntries().stream()
                        .map(entry -> toParsedPost(entry, fetchedAt))
                        .toList();
            }
        } catch (IOException | FeedException | RuntimeException exception) {
            throw new FeedReadException("Не удалось прочитать RSS-ленту.", exception);
        }
    }

    private ParsedPost toParsedPost(SyndEntry entry, Instant fetchedAt) {
        String title = normalize(entry.getTitle());
        String description = entry.getDescription() == null ? null : normalize(entry.getDescription().getValue());
        String link = normalize(entry.getLink());
        Instant entryPublishedAt = resolvePublishedAt(entry);
        Instant publishedAt = entryPublishedAt != null ? entryPublishedAt : fetchedAt;
        String seed = firstNonBlank(entry.getUri(), link);

        if (seed == null) {
            seed = String.join("|",
                    Objects.toString(title, ""),
                    Objects.toString(description, ""),
                    Objects.toString(link, ""),
                    entryPublishedAt == null ? "" : entryPublishedAt.toString()
            );
        }

        return new ParsedPost(HashUtils.sha256Hex(seed), title, description, link, publishedAt);
    }

    private Instant resolvePublishedAt(SyndEntry entry) {
        Date date = entry.getPublishedDate() != null ? entry.getPublishedDate() : entry.getUpdatedDate();
        return date == null ? null : date.toInstant();
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private String firstNonBlank(String first, String second) {
        String firstValue = normalize(first);
        return firstValue != null ? firstValue : normalize(second);
    }
}
