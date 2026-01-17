package com.codenicollas.secretnotes.utils;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class CryptoUtils {

    private static final Logger logger = LoggerFactory.getLogger(CryptoUtils.class);

    private static final String KEY_FILE = "key.secret";
    private static final String ALGORITHM = "AES";
    private static final int KEY_LENGTH = 16;

    private String secretKey;

    @PostConstruct
    private void initKey() {
        try {
            Path path = Paths.get(KEY_FILE);

            if (Files.exists(path)) {
                this.secretKey = Files.readString(path, StandardCharsets.UTF_8).trim();
                logger.info("Key loaded from: {}", path.toAbsolutePath());
            } else {
                String newKey = generateRandomKey(KEY_LENGTH);
                Files.writeString(path, newKey, StandardOpenOption.CREATE);

                this.secretKey = newKey;

                logger.info("New key generated at: {}", path.toAbsolutePath());
            }

            if (this.secretKey.getBytes(StandardCharsets.UTF_8).length != KEY_LENGTH) {
                throw new RuntimeException("Key file must contain exactly 16 characters");
            }

        } catch (IOException exception) {
            throw new RuntimeException("Failed to load/generate security key", exception);
        }
    }

    public String encrypt(String data) {
        try {
            SecretKeySpec key = new SecretKeySpec(this.secretKey.getBytes(StandardCharsets.UTF_8), ALGORITHM);
            Cipher cipher = Cipher.getInstance(ALGORITHM);

            cipher.init(Cipher.ENCRYPT_MODE, key);

            byte[] encryptedBytes = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception exception) {
            throw new RuntimeException("Encryption failed", exception);
        }
    }

    public String decrypt(String encryptedData) {
        try {
            SecretKeySpec key = new SecretKeySpec(this.secretKey.getBytes(StandardCharsets.UTF_8), ALGORITHM);
            Cipher cipher = Cipher.getInstance(ALGORITHM);

            cipher.init(Cipher.DECRYPT_MODE, key);

            byte[] decodedBytes = Base64.getDecoder().decode(encryptedData);

            return new String(cipher.doFinal(decodedBytes), StandardCharsets.UTF_8);
        } catch (Exception exception) {
            throw new RuntimeException("Decryption failed", exception);
        }
    }

    private String generateRandomKey(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < length; i++) {
            int randomIndex = random.nextInt(chars.length());
            stringBuilder.append(chars.charAt(randomIndex));
        }

        return stringBuilder.toString();
    }
}