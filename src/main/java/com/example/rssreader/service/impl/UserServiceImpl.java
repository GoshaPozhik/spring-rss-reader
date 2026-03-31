package com.example.rssreader.service.impl;

import com.example.rssreader.dto.UserRegisterDto;
import com.example.rssreader.exception.DuplicateResourceException;
import com.example.rssreader.dto.SessionUser;
import com.example.rssreader.model.User;
import com.example.rssreader.repository.UserRepository;
import com.example.rssreader.security.PasswordHasher;
import com.example.rssreader.service.UserService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public UserServiceImpl(UserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    @Transactional
    public void register(UserRegisterDto registerDto) {
        String salt = passwordHasher.generateSalt();
        User user = new User(
                null,
                registerDto.getUsername().trim(),
                passwordHasher.hash(registerDto.getPassword(), salt),
                salt,
                Instant.now()
        );

        try {
            userRepository.save(user);
        } catch (DuplicateKeyException exception) {
            throw new DuplicateResourceException("Пользователь с таким логином уже существует.");
        }
    }

    @Override
    public Optional<SessionUser> authenticate(String username, String password) {
        return userRepository.findByUsername(username.trim())
                .filter(user -> passwordHasher.matches(password, user.getPasswordSalt(), user.getPasswordHash()))
                .map(user -> new SessionUser(user.getId(), user.getUsername()));
    }
}
