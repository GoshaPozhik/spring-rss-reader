package com.example.rssreader.repository.jdbc;

import com.example.rssreader.model.User;
import com.example.rssreader.repository.UserRepository;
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
public class JdbcUserRepository implements UserRepository {

    private static final RowMapper<User> USER_ROW_MAPPER = (resultSet, rowNum) -> new User(
            resultSet.getLong("id"),
            resultSet.getString("username"),
            resultSet.getString("password_hash"),
            resultSet.getString("password_salt"),
            toInstant(resultSet.getTimestamp("created_at"))
    );

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcUserRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        List<User> users = jdbcTemplate.query(
                "SELECT id, username, password_hash, password_salt, created_at FROM users WHERE username = :username",
                new MapSqlParameterSource("username", username),
                USER_ROW_MAPPER
        );
        return users.stream().findFirst();
    }

    @Override
    public void save(User user) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        MapSqlParameterSource parameters = new MapSqlParameterSource()
                .addValue("username", user.getUsername())
                .addValue("passwordHash", user.getPasswordHash())
                .addValue("passwordSalt", user.getPasswordSalt())
                .addValue("createdAt", Timestamp.from(user.getCreatedAt()));

        jdbcTemplate.update("""
                        INSERT INTO users (username, password_hash, password_salt, created_at)
                        VALUES (:username, :passwordHash, :passwordSalt, :createdAt)
                        """,
                parameters,
                keyHolder,
                new String[]{"id"}
        );

        Number key = keyHolder.getKey();
        new User(
                key == null ? null : key.longValue(),
                user.getUsername(),
                user.getPasswordHash(),
                user.getPasswordSalt(),
                user.getCreatedAt()
        );
    }

    private static Instant toInstant(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }
}
