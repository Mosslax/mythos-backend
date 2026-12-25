package net.s1lentm4ple.mythos.runtime.file;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Set;

import net.s1lentm4ple.mythos.runtime.file.registry.FileRecordRegistry;
import net.s1lentm4ple.mythos.sdk.data.TypeRef;
import net.s1lentm4ple.mythos.sdk.file.ContentAssertion;
import net.s1lentm4ple.mythos.sdk.file.ContentIdUtils;
import net.s1lentm4ple.mythos.sdk.file.FileHandle;
import net.s1lentm4ple.mythos.sdk.file.FileRecord;
import net.s1lentm4ple.mythos.sdk.file.Metadata;
import net.s1lentm4ple.mythos.sdk.file.Refer;
import net.s1lentm4ple.mythos.sdk.file.ReferType;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ContentPromoterTest {

    @Test
    void promotesProvisionalRecord() {
        FileRecordRegistry registry = new FileRecordRegistry();
        FileRecord record = new FileRecord(
                "provisional:one",
                Set.of(),
                new Metadata());
        registry.put(record);
        FileHandle handle = new FileHandle("provisional:one");
        ContentPromoter promoter = new ContentPromoter(registry);
        byte[] content = "hello".getBytes(StandardCharsets.UTF_8);
        String digestHex = ContentPromoterTest.sha256(content);
        Refer refer = new Refer(ReferType.MEMORY, "memory:one");

        promoter.complete(handle, record, refer, content.length, digestHex);

        String canonicalId = ContentIdUtils.canonical(digestHex, content.length);
        Assertions.assertEquals(canonicalId, handle.getContentId());
        Assertions.assertNull(registry.get("provisional:one"));
        Assertions.assertNotNull(registry.get(canonicalId));
        Assertions.assertEquals(
                content.length,
                registry.get(canonicalId)
                        .getObservedMetadata()
                        .get("size", TypeRef.of(Long.class))
                        .get());
    }

    @Test
    void rejectsAssertionMismatch() {
        FileRecordRegistry registry = new FileRecordRegistry();
        FileRecord record = new FileRecord(
                "provisional:one",
                Set.of(),
                new Metadata());
        registry.put(record);
        FileHandle handle = new FileHandle("provisional:one");
        ContentPromoter promoter = new ContentPromoter(registry);
        byte[] content = "hello".getBytes(StandardCharsets.UTF_8);
        String digestHex = ContentPromoterTest.sha256(content);
        Refer refer = new Refer(
                ReferType.MEMORY,
                "memory:one",
                new ContentAssertion(99L, null, null));

        Assertions.assertThrows(IllegalStateException.class,
                () -> promoter.complete(
                        handle,
                        record,
                        refer,
                        content.length,
                        digestHex));
        Assertions.assertNotNull(registry.get("provisional:one"));
        Assertions.assertEquals("provisional:one", handle.getContentId());
    }

    private static String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
