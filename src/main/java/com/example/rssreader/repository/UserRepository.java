package com.example.rssreader.repository;

import com.example.rssreader.model.User;

import java.util.Optional;

public interface UserRepository {

    Optional<User> findByUsername(String username);

    void save(User user);
}
