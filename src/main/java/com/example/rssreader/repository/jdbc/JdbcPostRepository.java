package com.example.rssreader.repository.jdbc;

import com.example.rssreader.model.ParsedPost;
import com.example.rssreader.model.Post;
import com.example.rssreader.repository.PostRepository;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcPostRepository implements PostRepository {

    private static final RowMapper<Post> POST_ROW_MAPPER = (resultSet, rowNum) -> new Post(
            resultSet.getLong("id"),
            resultSet.getLong("source_id"),
            resultSet.getString("source_title"),
            resultSet.getString("title"),
            resultSet.getString("description"),
            resultSet.getString("link"),
            toInstant(resultSet.getTimestamp("published_at"))
    );

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public JdbcPostRepository(JdbcTemplate jdbcTemplate, NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }

    @Override
    public void saveNewPosts(long sourceId, List<ParsedPost> posts) {
        if (posts == null || posts.isEmpty()) {
            return;
        }

        jdbcTemplate.batchUpdate("""
                        INSERT INTO posts (source_id, entry_key, title, description, link, published_at)
                        VALUES (?, ?, ?, ?, ?, ?)
                        ON CONFLICT (source_id, entry_key) DO NOTHING
                        """,
                new BatchPreparedStatementSetter() {
                    @Override
                    public void setValues(PreparedStatement preparedStatement, int index) throws SQLException {
                        ParsedPost post = posts.get(index);
                        preparedStatement.setLong(1, sourceId);
                        preparedStatement.setString(2, post.getEntryKey());
                        preparedStatement.setString(3, post.getTitle());
                        preparedStatement.setString(4, post.getDescription());
                        preparedStatement.setString(5, post.getLink());
                        preparedStatement.setTimestamp(6, Timestamp.from(post.getPublishedAt()));
                    }

                    @Override
                    public int getBatchSize() {
                        return posts.size();
                    }
                }
        );
    }

    @Override
    public List<Post> findPageByUserId(long userId, int offset, int limit) {
        return namedParameterJdbcTemplate.query("""
                        SELECT p.id,
                               p.source_id,
                               s.title AS source_title,
                               p.title,
                               p.description,
                               p.link,
                               p.published_at
                        FROM posts p
                        JOIN rss_sources s ON s.id = p.source_id
                        WHERE s.user_id = :userId
                        ORDER BY p.published_at DESC, p.id DESC
                        LIMIT :limit OFFSET :offset
                        """,
                new MapSqlParameterSource()
                        .addValue("userId", userId)
                        .addValue("limit", limit)
                        .addValue("offset", offset),
                POST_ROW_MAPPER
        );
    }

    @Override
    public long countByUserId(long userId) {
        Long count = namedParameterJdbcTemplate.queryForObject("""
                        SELECT COUNT(*)
                        FROM posts p
                        JOIN rss_sources s ON s.id = p.source_id
                        WHERE s.user_id = :userId
                        """,
                new MapSqlParameterSource("userId", userId),
                Long.class
        );
        return count == null ? 0 : count;
    }

    @Override
    public Optional<Post> findByIdAndUserId(long postId, long userId) {
        List<Post> posts = namedParameterJdbcTemplate.query("""
                        SELECT p.id,
                               p.source_id,
                               s.title AS source_title,
                               p.title,
                               p.description,
                               p.link,
                               p.published_at
                        FROM posts p
                        JOIN rss_sources s ON s.id = p.source_id
                        WHERE p.id = :postId AND s.user_id = :userId
                        """,
                new MapSqlParameterSource()
                        .addValue("postId", postId)
                        .addValue("userId", userId),
                POST_ROW_MAPPER
        );
        return posts.stream().findFirst();
    }

    private static Instant toInstant(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }
}
