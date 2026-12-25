package net.s1lentm4ple.mythos.runtime.file;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Set;

import net.s1lentm4ple.mythos.runtime.file.registry.FileRecordRegistry;
import net.s1lentm4ple.mythos.runtime.file.resolver.ContentResolverDispatcher;
import net.s1lentm4ple.mythos.runtime.file.resolver.ReferResolver;
import net.s1lentm4ple.mythos.sdk.file.ContentIdUtils;
import net.s1lentm4ple.mythos.sdk.file.FileHandle;
import net.s1lentm4ple.mythos.sdk.file.FileRecord;
import net.s1lentm4ple.mythos.sdk.file.Metadata;
import net.s1lentm4ple.mythos.sdk.file.Refer;
import net.s1lentm4ple.mythos.sdk.file.ReferType;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class RuntimeFileAccessTest {

    @Test
    void delegatesContentResolution() throws IOException {
        FileRecord record = new FileRecord(
                "provisional:content",
                Set.of(new Refer(ReferType.MEMORY, "memory:test")),
                new Metadata());
        InputStream content = new ByteArrayInputStream(new byte[]{1});
        RuntimeFileAccess access = new RuntimeFileAccess(
                RuntimeFileAccessTest.registryReturning(record),
                RuntimeFileAccessTest.dispatcherReturning(content));

        FileHandle handle = new FileHandle(record.getContentId());

        Assertions.assertArrayEquals(
                new byte[]{1},
                access.getContent(handle).readAllBytes());
        Assertions.assertTrue(ContentIdUtils.isCanonical(handle.getContentId()));
    }

    @Test
    void delegatesRefersAsImmutableSnapshot() {
        // 期望：getRefers 从注册表读取当前记录，并返回不可修改的 refer 快照。
        Set<Refer> refs = Set.of(new Refer(ReferType.MEMORY, "memory:test"));
        FileRecord record = new FileRecord(
                "provisional:content",
                refs,
                new Metadata());
        RuntimeFileAccess access = new RuntimeFileAccess(
                RuntimeFileAccessTest.registryReturning(record),
                new ContentResolverDispatcher(List.of()));

        Set<Refer> snapshot = access.getRefers(record.getContentId());

        Assertions.assertEquals(refs, snapshot);
        Assertions.assertThrows(UnsupportedOperationException.class,
                () -> snapshot.add(new Refer(ReferType.MEMORY, "memory:other")));
    }

    @Test
    void rejectsUnknownContentId() {
        RuntimeFileAccess access = new RuntimeFileAccess(
                RuntimeFileAccessTest.registryReturning(null),
                new ContentResolverDispatcher(List.of()));

        Assertions.assertThrows(IllegalArgumentException.class,
                () -> access.getContent(new FileHandle("provisional:missing")));
    }

    @Test
    void rejectsNullDependencies() {
        Assertions.assertThrows(NullPointerException.class,
                () -> new RuntimeFileAccess(
                        null,
                        new ContentResolverDispatcher(List.of())));
        Assertions.assertThrows(NullPointerException.class,
                () -> new RuntimeFileAccess(
                        RuntimeFileAccessTest.registryReturning(null),
                        null));
    }

    private static FileRecordRegistry registryReturning(FileRecord record) {
        FileRecordRegistry registry = new FileRecordRegistry();
        if (record != null) {
            registry.put(record);
        }
        return registry;
    }

    private static ContentResolverDispatcher dispatcherReturning(
            InputStream content) {
        ReferResolver resolver = new ReferResolver() {
            @Override
            public boolean supports(Refer refer) {
                return true;
            }

            @Override
            public InputStream resolve(Refer refer) {
                return content;
            }
        };
        return new ContentResolverDispatcher(List.of(resolver));
    }
}
