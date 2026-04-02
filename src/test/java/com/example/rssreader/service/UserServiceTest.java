package com.example.rssreader.service;

import com.example.rssreader.dto.UserRegisterDto;
import com.example.rssreader.dto.SessionUser;
import com.example.rssreader.model.User;
import com.example.rssreader.repository.UserRepository;
import com.example.rssreader.security.PasswordHasher;
import com.example.rssreader.security.impl.Pbkdf2PasswordHasher;
import com.example.rssreader.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private final PasswordHasher passwordHasher = new Pbkdf2PasswordHasher();

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository, passwordHasher);
    }

    @Test
    void registerHashesPasswordWithSalt() {
        UserRegisterDto registerDto = new UserRegisterDto();
        registerDto.setUsername("reader");
        registerDto.setPassword("secret123");
        registerDto.setConfirmPassword("secret123");

        userService.register(registerDto);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertEquals("reader", savedUser.getUsername());
        assertNotEquals("secret123", savedUser.getPasswordHash());
        assertNotNull(savedUser.getPasswordSalt());
        assertNotNull(savedUser.getCreatedAt());
    }

    @Test
    void authenticateReturnsSessionUserForValidPassword() {
        String salt = passwordHasher.generateSalt();
        User user = new User(7L, "reader", passwordHasher.hash("secret123", salt), salt, Instant.now());
        when(userRepository.findByUsername("reader")).thenReturn(Optional.of(user));

        Optional<SessionUser> result = userService.authenticate("reader", "secret123");

        assertTrue(result.isPresent());
        assertEquals(7L, result.get().getId());
        assertEquals("reader", result.get().getUsername());
    }

    @Test
    void authenticateReturnsEmptyForInvalidPassword() {
        String salt = passwordHasher.generateSalt();
        User user = new User(7L, "reader", passwordHasher.hash("secret123", salt), salt, Instant.now());
        when(userRepository.findByUsername("reader")).thenReturn(Optional.of(user));

        Optional<SessionUser> result = userService.authenticate("reader", "wrong-password");

        assertTrue(result.isEmpty());
    }
}
