package com.example.rssreader.model;

import java.time.Instant;
import java.util.Objects;

public final class User {
    private final Long id;
    private final String username;
    private final String passwordHash;
    private final String passwordSalt;
    private final Instant createdAt;

    public User(Long id, String username, String passwordHash, String passwordSalt, Instant createdAt) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.passwordSalt = passwordSalt;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getPasswordSalt() {
        return passwordSalt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Long id() {
        return id;
    }

    public String username() {
        return username;
    }

    public String passwordHash() {
        return passwordHash;
    }

    public String passwordSalt() {
        return passwordSalt;
    }

    public Instant createdAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (User) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.username, that.username) &&
                Objects.equals(this.passwordHash, that.passwordHash) &&
                Objects.equals(this.passwordSalt, that.passwordSalt) &&
                Objects.equals(this.createdAt, that.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username, passwordHash, passwordSalt, createdAt);
    }

    @Override
    public String toString() {
        return "User[" +
                "id=" + id + ", " +
                "username=" + username + ", " +
                "passwordHash=" + passwordHash + ", " +
                "passwordSalt=" + passwordSalt + ", " +
                "createdAt=" + createdAt + ']';
    }

}
