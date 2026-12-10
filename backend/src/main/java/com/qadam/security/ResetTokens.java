package com.qadam.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

/**
 * Pure helpers (no Spring) for "forgot password" links.
 * The link contains a long random token. Only its SHA-256 hash is stored in the database, so even somebody who
 * can read the table cannot use the links. A token works once and only for TTL_MINUTES.
 */
public final class ResetTokens {

    public static final long TTL_MINUTES = 30;
    private static final SecureRandom RANDOM = new SecureRandom();

    private ResetTokens() {
    }

    /** 32 random bytes = 256 bits, written as 43 URL-safe characters. */
    public static String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /** SHA-256 as 64 hex characters. */
    public static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is always available in Java", e);
        }
    }

    /** A token can be used when it was not used before and has not expired yet. */
    public static boolean isUsable(LocalDateTime expiresAt, LocalDateTime usedAt, LocalDateTime now) {
        return usedAt == null && now.isBefore(expiresAt);
    }
}
