package com.example.rssreader.security;

public interface PasswordHasher {

    String generateSalt();

    String hash(String rawPassword, String salt);

    boolean matches(String rawPassword, String salt, String encodedPassword);
}
