package com.example.rssreader.repository.jdbc;

import com.example.rssreader.model.RssSource;
import com.example.rssreader.repository.SourceRepository;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcSourceRepository implements SourceRepository {

    private static final RowMapper<RssSource> SOURCE_ROW_MAPPER = (resultSet, rowNum) -> new RssSource(
            resultSet.getLong("id"),
            resultSet.getLong("user_id"),
            resultSet.getString("title"),
            resultSet.getString("url"),
            toInstant(resultSet.getTimestamp("created_at"))
    );

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcSourceRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<RssSource> findByUserId(long userId) {
        return jdbcTemplate.query("""
                        SELECT id, user_id, title, url, created_at
                        FROM rss_sources
                        WHERE user_id = :userId
                        ORDER BY created_at DESC
                        """,
                new MapSqlParameterSource("userId", userId),
                SOURCE_ROW_MAPPER
        );
    }

    @Override
    public Optional<RssSource> findById(long id) {
        List<RssSource> sources = jdbcTemplate.query("""
                        SELECT id, user_id, title, url, created_at
                        FROM rss_sources
                        WHERE id = :id
                        """,
                new MapSqlParameterSource("id", id),
                SOURCE_ROW_MAPPER
        );
        return sources.stream().findFirst();
    }

    @Override
    public void save(RssSource source) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        MapSqlParameterSource parameters = new MapSqlParameterSource()
                .addValue("userId", source.getUserId())
                .addValue("title", source.getTitle())
                .addValue("url", source.getUrl())
                .addValue("createdAt", Timestamp.from(source.getCreatedAt()));

        jdbcTemplate.update("""
                        INSERT INTO rss_sources (user_id, title, url, created_at)
                        VALUES (:userId, :title, :url, :createdAt)
                        """,
                parameters,
                keyHolder,
                new String[]{"id"}
        );

        Number key = keyHolder.getKey();
        new RssSource(key == null ? null : key.longValue(), source.getUserId(), source.getTitle(), source.getUrl(), source.getCreatedAt());
    }

    @Override
    public void deleteById(long id) {
        jdbcTemplate.update(
                "DELETE FROM rss_sources WHERE id = :id",
                new MapSqlParameterSource("id", id)
        );
    }

    private static Instant toInstant(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }
}
