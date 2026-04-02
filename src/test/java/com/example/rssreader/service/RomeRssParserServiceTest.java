package com.example.rssreader.service;

import com.example.rssreader.model.ParsedPost;
import com.example.rssreader.service.impl.RomeRssParserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class RomeRssParserServiceTest {

    private final RssParserService rssParserService = new RomeRssParserService(1_000, 1_000);

    @TempDir
    Path tempDir;

    @Test
    void readGeneratesStableKeysForEntriesWithoutUriLinkAndDate() throws Exception {
        Path feedFile = writeFeed("stable.xml", """
                <?xml version="1.0" encoding="UTF-8"?>
                <rss version="2.0">
                  <channel>
                    <title>Test feed</title>
                    <link>https://example.com</link>
                    <description>Sample feed</description>
                    <item>
                      <title>Same post</title>
                      <description>Stable body</description>
                    </item>
                  </channel>
                </rss>
                """);

        List<ParsedPost> firstRead = rssParserService.read(feedFile.toUri().toString());
        Thread.sleep(20L);
        List<ParsedPost> secondRead = rssParserService.read(feedFile.toUri().toString());

        assertEquals(1, firstRead.size());
        assertEquals(1, secondRead.size());
        assertEquals(firstRead.get(0).getEntryKey(), secondRead.get(0).getEntryKey());
    }

    @Test
    void readUsesPublishedDateToDifferentiateFallbackKeys() throws IOException {
        Path feedFile = writeFeed("dated.xml", """
                <?xml version="1.0" encoding="UTF-8"?>
                <rss version="2.0">
                  <channel>
                    <title>Test feed</title>
                    <link>https://example.com</link>
                    <description>Sample feed</description>
                    <item>
                      <title>Repeated post</title>
                      <description>Same body</description>
                      <pubDate>Wed, 20 Mar 2024 10:15:00 GMT</pubDate>
                    </item>
                    <item>
                      <title>Repeated post</title>
                      <description>Same body</description>
                      <pubDate>Thu, 21 Mar 2024 10:15:00 GMT</pubDate>
                    </item>
                  </channel>
                </rss>
                """);

        List<ParsedPost> posts = rssParserService.read(feedFile.toUri().toString());

        assertEquals(2, posts.size());
        assertNotEquals(posts.get(0).getEntryKey(), posts.get(1).getEntryKey());
    }

    private Path writeFeed(String fileName, String content) throws IOException {
        Path feedFile = tempDir.resolve(fileName);
        Files.writeString(feedFile, content);
        return feedFile;
    }
}
