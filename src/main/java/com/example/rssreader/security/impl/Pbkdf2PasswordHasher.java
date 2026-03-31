package com.example.rssreader.security.impl;

import com.example.rssreader.security.PasswordHasher;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.HexFormat;

@Component
public class Pbkdf2PasswordHasher implements PasswordHasher {

    private static final int ITERATIONS = 65_536;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        secureRandom.nextBytes(salt);
        return HexFormat.of().formatHex(salt);
    }

    @Override
    public String hash(String rawPassword, String salt) {
        byte[] saltBytes = HexFormat.of().parseHex(salt);
        PBEKeySpec keySpec = new PBEKeySpec(rawPassword.toCharArray(), saltBytes, ITERATIONS, KEY_LENGTH);
        try {
            SecretKeyFactory secretKeyFactory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return HexFormat.of().formatHex(secretKeyFactory.generateSecret(keySpec).getEncoded());
        } catch (NoSuchAlgorithmException | InvalidKeySpecException exception) {
            throw new IllegalStateException("Cannot hash password.", exception);
        } finally {
            keySpec.clearPassword();
        }
    }

    @Override
    public boolean matches(String rawPassword, String salt, String encodedPassword) {
        String actualHash = hash(rawPassword, salt);
        return MessageDigest.isEqual(
                actualHash.getBytes(StandardCharsets.UTF_8),
                encodedPassword.getBytes(StandardCharsets.UTF_8)
        );
    }
}
