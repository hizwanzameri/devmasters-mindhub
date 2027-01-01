package com.example.mindhub.service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import org.springframework.stereotype.Component;

// Passwords are stored as "salt:hash", never as plain text
@Component
public class PasswordService {
    private static final int ITERATIONS = 210_000;

    public String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        Base64.Encoder encoder = Base64.getEncoder();
        return encoder.encodeToString(salt) + ":" + encoder.encodeToString(hash(password, salt));
    }

    public boolean matches(String password, String saved) {
        String[] parts = saved.split(":");
        Base64.Decoder decoder = Base64.getDecoder();

        return MessageDigest.isEqual(decoder.decode(parts[1]), hash(password, decoder.decode(parts[0])));
    }

    private byte[] hash(String password, byte[] salt) {
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256))
                    .getEncoded();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Password could not be hashed.", exception);
        }
    }
}
