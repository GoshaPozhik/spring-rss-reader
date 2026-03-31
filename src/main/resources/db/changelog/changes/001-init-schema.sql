CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(64) NOT NULL UNIQUE,
    password_hash VARCHAR(128) NOT NULL,
    password_salt VARCHAR(64) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE rss_sources (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(120) NOT NULL,
    url VARCHAR(500) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_rss_sources_user_url UNIQUE (user_id, url)
);

CREATE TABLE posts (
    id BIGSERIAL PRIMARY KEY,
    source_id BIGINT NOT NULL REFERENCES rss_sources(id) ON DELETE CASCADE,
    entry_key VARCHAR(128) NOT NULL,
    title VARCHAR(500),
    description TEXT,
    link VARCHAR(1000),
    published_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_posts_source_entry_key UNIQUE (source_id, entry_key)
);

CREATE INDEX idx_rss_sources_user_id ON rss_sources (user_id);
CREATE INDEX idx_posts_source_id ON posts (source_id);
CREATE INDEX idx_posts_published_at ON posts (published_at DESC);
