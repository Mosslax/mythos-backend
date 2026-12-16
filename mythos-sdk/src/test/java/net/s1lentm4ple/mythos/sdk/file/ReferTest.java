package net.s1lentm4ple.mythos.sdk.file;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ReferTest {

    @Test
    void defaultsAssertionAndHints() {
        Refer refer = new Refer(ReferType.URL, "https://example.test/a");

        Assertions.assertNull(refer.getAssertion());
        Assertions.assertNotNull(refer.getHints());
        Assertions.assertTrue(refer.getHints().isEmpty());
    }

    @Test
    void keepsProvidedFields() {
        ContentAssertion assertion = new ContentAssertion(4L, "sha256:abc", "v1");
        Metadata hints = new Metadata();
        Refer refer = new Refer(ReferType.URL, "https://example.test/a", assertion, hints);

        Assertions.assertEquals(ReferType.URL, refer.getType());
        Assertions.assertEquals("https://example.test/a", refer.getUrl());
        Assertions.assertSame(assertion, refer.getAssertion());
        Assertions.assertSame(hints, refer.getHints());
    }

    @Test
    void rejectsNullTypeOrUrl() {
        Assertions.assertThrows(NullPointerException.class,
                () -> new Refer(null, "https://example.test/a"));
        Assertions.assertThrows(NullPointerException.class,
                () -> new Refer(ReferType.URL, null));
    }

    @Test
    void assertionRequiresAtLeastOneSignal() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new ContentAssertion(null, null, null));
    }

    @Test
    void assertionRejectsNegativeSize() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new ContentAssertion(-1L, null, null));
    }

    @Test
    void assertionNormalizesBlankFields() {
        // 期望：空白 digest/version 归一化为 null，size 保持不变。
        ContentAssertion assertion = new ContentAssertion(4L, "  ", "  ");

        Assertions.assertNull(assertion.getDigest());
        Assertions.assertNull(assertion.getVersion());
    }
}
