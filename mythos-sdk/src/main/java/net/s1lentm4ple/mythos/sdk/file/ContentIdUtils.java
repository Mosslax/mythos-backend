package net.s1lentm4ple.mythos.sdk.file;

import java.util.Locale;
import java.util.UUID;

/**
 * Helpers for creating and recognizing canonical and provisional content ids.
 */
public final class ContentIdUtils {
    private static final String SHA256_PREFIX = "sha256:";
    private static final String PROVISIONAL_PREFIX = "provisional:";

    private ContentIdUtils() {
    }

    public static String canonical(String digestHex, long size) {
        if (size < 0) {
            throw new IllegalArgumentException("size must be non-negative");
        }
        return SHA256_PREFIX + normalizeDigest(digestHex) + ":" + size;
    }

    public static String provisional() {
        return provisional(UUID.randomUUID().toString());
    }

    public static String provisional(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("token must not be blank");
        }
        return PROVISIONAL_PREFIX + token;
    }

    public static boolean isCanonical(String contentId) {
        if (contentId == null || !contentId.startsWith(SHA256_PREFIX)) {
            return false;
        }
        String rest = contentId.substring(SHA256_PREFIX.length());
        int separator = rest.lastIndexOf(':');
        if (separator < 0) {
            return false;
        }
        if (!isSha256Hex(rest.substring(0, separator))) {
            return false;
        }
        try {
            return Long.parseLong(rest.substring(separator + 1)) >= 0;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    public static boolean isProvisional(String contentId) {
        return contentId != null
                && contentId.startsWith(PROVISIONAL_PREFIX)
                && contentId.length() > PROVISIONAL_PREFIX.length();
    }

    public static boolean isValid(String contentId) {
        return isCanonical(contentId) || isProvisional(contentId);
    }

    private static String normalizeDigest(String digestHex) {
        if (digestHex == null) {
            throw new NullPointerException("digestHex");
        }
        String normalized = digestHex.toLowerCase(Locale.ROOT);
        if (!isSha256Hex(normalized)) {
            throw new IllegalArgumentException("digest must be 64 lowercase hex characters");
        }
        return normalized;
    }

    private static boolean isSha256Hex(String value) {
        return value != null
                && value.length() == 64
                && value.chars().allMatch(ContentIdUtils::isLowerHex);
    }

    private static boolean isLowerHex(int ch) {
        return (ch >= '0' && ch <= '9') || (ch >= 'a' && ch <= 'f');
    }
}
