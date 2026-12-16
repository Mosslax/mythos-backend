package net.s1lentm4ple.mythos.sdk.file;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class FileHandleAccessTest {

    @AfterEach
    void resetAccess() {
        FileAccessHolder.clear();
    }

    @Test
    void requiresNonBlankContentId() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new FileHandle(" "));
    }

    @Test
    void defaultsDeclaredMetadata() {
        FileHandle handle = new FileHandle("sha256:abc:1");

        Assertions.assertNotNull(handle.getDeclaredMetadata());
        Assertions.assertTrue(handle.getDeclaredMetadata().isEmpty());
    }

    @Test
    void replacesContentId() {
        FileHandle handle = new FileHandle("provisional:uuid");

        handle.setContentId("sha256:abc:1");

        Assertions.assertEquals("sha256:abc:1", handle.getContentId());
    }

    @Test
    void delegatesContentAndRefers() {
        // 期望：FileHandle 不解析内容，只委托 FileAccess，且 getRefers 返回不可变快照。
        FileHandle handle = new FileHandle("sha256:abc:1");
        InputStream content = new ByteArrayInputStream(new byte[]{1});
        List<Refer> refers = List.of(new Refer(ReferType.URL, "https://example.test/a"));
        FileAccessHolder.set(new FileAccess() {
            @Override
            public InputStream getContent(String contentId) {
                return content;
            }

            @Override
            public List<Refer> getRefers(String contentId) {
                return refers;
            }
        });

        Assertions.assertSame(content, handle.getContent());
        Assertions.assertEquals(refers, handle.getRefers());
        Assertions.assertThrows(UnsupportedOperationException.class,
                () -> handle.getRefers().add(new Refer(ReferType.URL, "https://example.test/b")));
    }

    @Test
    void rejectsUnregisteredAccess() {
        Assertions.assertThrows(IllegalStateException.class,
                () -> new FileHandle("sha256:abc:1").getContent());
    }
}
