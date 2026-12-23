package net.s1lentm4ple.mythos.sdk.file;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class FileRecordTest {

    @Test
    void defaultsEmptyRefsAndObservedMetadata() {
        FileRecord record = new FileRecord("sha256:abc:1");

        Assertions.assertTrue(record.getRefs().isEmpty());
        Assertions.assertNotNull(record.getObservedMetadata());
    }

    @Test
    void copiesRefsAndKeepsThemImmutable() {
        // 期望：构造时复制 refs，外部列表后续变化不影响 FileRecord，且 getRefs 返回不可变列表。
        Set<Refer> refs = new HashSet<>(Set.of(
                new Refer(ReferType.URL, "https://example.test/a")));
        FileRecord record = new FileRecord("sha256:abc:1", refs, new Metadata());

        refs.clear();

        Assertions.assertEquals(1, record.getRefs().size());
        Assertions.assertThrows(UnsupportedOperationException.class,
                () -> record.getRefs().add(new Refer(ReferType.URL, "https://example.test/b")));
    }

    @Test
    void equalsByContentId() {
        FileRecord first = new FileRecord("sha256:abc:1");
        FileRecord second = new FileRecord("sha256:abc:1",
                Set.of(new Refer(ReferType.URL, "https://example.test/a")), new Metadata());

        Assertions.assertEquals(first, second);
    }

    @Test
    void rejectsBlankContentId() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new FileRecord(" "));
    }
}
