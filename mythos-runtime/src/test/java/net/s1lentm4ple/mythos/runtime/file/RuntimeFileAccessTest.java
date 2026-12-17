package net.s1lentm4ple.mythos.runtime.file;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

import net.s1lentm4ple.mythos.runtime.file.registry.FileRecordRegistry;
import net.s1lentm4ple.mythos.sdk.file.FileRecord;
import net.s1lentm4ple.mythos.sdk.file.Metadata;
import net.s1lentm4ple.mythos.sdk.file.Refer;
import net.s1lentm4ple.mythos.sdk.file.ReferType;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class RuntimeFileAccessTest {

    @Test
    void delegatesContentResolution() {
        FileRecord record = new FileRecord("provisional:content");
        InputStream content = new ByteArrayInputStream(new byte[]{1});
        RuntimeFileAccess access = new RuntimeFileAccess(
                RuntimeFileAccessTest.registryReturning(record),
                resolved -> content);

        Assertions.assertSame(content, access.getContent(record.getContentId()));
    }

    @Test
    void delegatesRefersAsImmutableSnapshot() {
        // 期望：getRefers 从注册表读取当前记录，并返回不可修改的 refer 快照。
        List<Refer> refs = List.of(new Refer(ReferType.MEMORY, "memory:test"));
        FileRecord record = new FileRecord(
                "provisional:content",
                refs,
                new Metadata());
        RuntimeFileAccess access = new RuntimeFileAccess(
                RuntimeFileAccessTest.registryReturning(record),
                resolved -> null);

        List<Refer> snapshot = access.getRefers(record.getContentId());

        Assertions.assertEquals(refs, snapshot);
        Assertions.assertThrows(UnsupportedOperationException.class,
                () -> snapshot.add(new Refer(ReferType.MEMORY, "memory:other")));
    }

    @Test
    void rejectsUnknownContentId() {
        RuntimeFileAccess access = new RuntimeFileAccess(
                RuntimeFileAccessTest.registryReturning(null),
                resolved -> null);

        Assertions.assertThrows(IllegalArgumentException.class,
                () -> access.getContent("provisional:missing"));
    }

    @Test
    void rejectsNullDependencies() {
        Assertions.assertThrows(NullPointerException.class,
                () -> new RuntimeFileAccess(null, resolved -> null));
        Assertions.assertThrows(NullPointerException.class,
                () -> new RuntimeFileAccess(
                        RuntimeFileAccessTest.registryReturning(null),
                        null));
    }

    private static FileRecordRegistry registryReturning(FileRecord record) {
        return new FileRecordRegistry() {
            @Override
            public FileRecord get(String contentId) {
                return record;
            }

            @Override
            public void put(FileRecord record) {
            }

            @Override
            public boolean putIfAbsent(FileRecord record) {
                return false;
            }

            @Override
            public FileRecord remove(String contentId) {
                return null;
            }
        };
    }
}
