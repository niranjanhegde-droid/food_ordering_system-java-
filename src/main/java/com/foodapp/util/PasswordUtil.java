package com.foodapp.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Handles secure password hashing.
 * Algorithm: SHA-256( plainPassword + salt ), hex encoded.
 * A random salt is generated per user at registration time and stored
 * alongside the hash, so no two users (even with the same password)
 * share a hash, and rainbow-table attacks are defeated.
 */
public class PasswordUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generateSalt() {
        byte[] saltBytes = new byte[16];
        RANDOM.nextBytes(saltBytes);
        return Base64.getEncoder().encodeToString(saltBytes);
    }

    public static String hashPassword(String plainPassword, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update((plainPassword + salt).getBytes("UTF-8"));
            byte[] hashBytes = digest.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("Unable to hash password", e);
        }
    }

    public static boolean verifyPassword(String plainPassword, String salt, String storedHash) {
        String computed = hashPassword(plainPassword, salt);
        return computed.equalsIgnoreCase(storedHash);
    }
}
