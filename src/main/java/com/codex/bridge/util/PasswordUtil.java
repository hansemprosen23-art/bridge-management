package com.codex.bridge.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public final class PasswordUtil {
    private static final String SALT = "bridge-management-system2:2026";

    private PasswordUtil() {}

    /**
     * Hash a password with a fixed project salt and the user's username.
     * This is intentionally lightweight for the course project; production
     * systems should use BCrypt/Argon2 instead.
     */
    public static String hash(String username, String password) {
        String source = String.valueOf(username) + ":" + String.valueOf(password) + ":" + SALT;
        return sha256(source);
    }

    public static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(String.valueOf(input).getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte item : encoded) builder.append(String.format("%02x", item));
            return builder.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot hash password", ex);
        }
    }
}
