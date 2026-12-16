package net.s1lentm4ple.mythos.sdk.file;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ContentIdUtilsTest {

    @Test
    void buildsCanonicalId() {
        // 期望：digest 统一为小写，并拼成 sha256:<digest>:<size>。
        String digest = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

        Assertions.assertEquals(
                "sha256:" + digest + ":42",
                ContentIdUtils.canonical(digest.toUpperCase(), 42L));
    }

    @Test
    void buildsProvisionalId() {
        Assertions.assertTrue(ContentIdUtils.provisional().startsWith("provisional:"));
        Assertions.assertEquals(
                "provisional:token",
                ContentIdUtils.provisional("token"));
    }

    @Test
    void recognizesSchemes() {
        String canonical = "sha256:0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef:1";
        String provisional = "provisional:token";

        Assertions.assertTrue(ContentIdUtils.isCanonical(canonical));
        Assertions.assertTrue(ContentIdUtils.isProvisional(provisional));
        Assertions.assertTrue(ContentIdUtils.isValid(canonical));
        Assertions.assertTrue(ContentIdUtils.isValid(provisional));
        Assertions.assertFalse(ContentIdUtils.isValid("plain-id"));
    }

    @Test
    void rejectsBadInput() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> ContentIdUtils.canonical("short", 1L));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> ContentIdUtils.canonical(
                        "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
                        -1L));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> ContentIdUtils.provisional(" "));
    }
}
