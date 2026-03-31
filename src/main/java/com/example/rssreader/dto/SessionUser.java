package com.example.rssreader.dto;

import com.example.rssreader.exception.AuthenticationException;
import jakarta.servlet.http.HttpSession;

import java.util.Objects;

public final class SessionUser {

    public static final String SESSION_KEY = "sessionUser";
    private final Long id;
    private final String username;

    public SessionUser(Long id, String username) {
        this.id = id;
        this.username = username;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public static SessionUser getSessionUserFromSession(HttpSession session) {
        if (session == null) {
            throw new AuthenticationException("Необходимо войти в систему.");
        }
        Object value = session.getAttribute(SESSION_KEY);
        if (value instanceof SessionUser sessionUser) {
            return sessionUser;
        }
        throw new AuthenticationException("Необходимо войти в систему.");
    }

    public Long id() {
        return id;
    }

    public String username() {
        return username;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (SessionUser) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.username, that.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username);
    }

    @Override
    public String toString() {
        return "SessionUser[" +
                "id=" + id + ", " +
                "username=" + username + ']';
    }

}
