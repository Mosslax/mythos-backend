package net.s1lentm4ple.mythos.runtime.file.registry;

import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

import net.s1lentm4ple.mythos.sdk.data.TypeRef;
import net.s1lentm4ple.mythos.sdk.file.FileRecord;
import net.s1lentm4ple.mythos.sdk.file.Metadata;
import net.s1lentm4ple.mythos.sdk.file.Refer;
import net.s1lentm4ple.mythos.sdk.file.ReferType;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class FileRecordStoreTest {

    @Test
    void registryStoresReplacesAndRemovesRecords() {
        // 期望：putIfAbsent 仅首次成功，put 覆盖旧记录，remove 返回并删除旧记录。
        FileRecordRegistry registry = new FileRecordRegistry();
        FileRecord first = new FileRecord("provisional:one");

        Assertions.assertTrue(registry.putIfAbsent(first));
        Assertions.assertFalse(registry.putIfAbsent(new FileRecord("provisional:one")));
        Assertions.assertSame(first, registry.get("provisional:one"));

        FileRecord replacement = new FileRecord(
                "provisional:one",
                List.of(new Refer(ReferType.MEMORY, "memory:one")),
                new Metadata());
        registry.put(replacement);

        Assertions.assertSame(replacement, registry.get("provisional:one"));
        Assertions.assertSame(replacement, registry.remove("provisional:one"));
        Assertions.assertNull(registry.get("provisional:one"));
    }

    @Test
    void registryAddsAndRemovesRefersByCopyOnWrite() {
        // 期望：增删 refer 都生成新的 FileRecord，旧的 FileRecord 和旧快照保持不变。
        FileRecordRegistry registry = new FileRecordRegistry();
        Refer memory = new Refer(ReferType.MEMORY, "memory:one");
        FileRecord original = new FileRecord(
                "provisional:one",
                List.of(memory),
                new Metadata());
        registry.put(original);

        Refer url = new Refer(ReferType.URL, "https://example.test/a");
        registry.addRefers("provisional:one", List.of(url, memory));

        FileRecord withUrl = registry.get("provisional:one");
        Assertions.assertNotSame(original, withUrl);
        Assertions.assertEquals(Set.of(memory, url), withUrl.getRefs());

        registry.removeRefers("provisional:one", List.of(memory));

        FileRecord withoutMemory = registry.get("provisional:one");
        Assertions.assertEquals(Set.of(url), withoutMemory.getRefs());
        Assertions.assertEquals(Set.of(memory), original.getRefs());
    }

    @Test
    void observeMergesLockedObservations() {
        // 期望：锁定的观测值批量写入 observedMetadata；同一字段再次写入不同值会失败。
        FileRecordRegistry registry = new FileRecordRegistry();
        registry.put(new FileRecord("provisional:one"));

        Metadata observations = new Metadata()
                .setAndLock("size", TypeRef.of(Long.class), 1024L)
                .setAndLock("digest", TypeRef.of(String.class), "abc");
        registry.observe("provisional:one", observations);

        Metadata observed = registry.get("provisional:one").getObservedMetadata();
        Assertions.assertEquals(1024L,
                observed.get("size", TypeRef.of(Long.class)).get());
        Assertions.assertEquals("abc",
                observed.get("digest", TypeRef.of(String.class)).get());
        Assertions.assertThrows(IllegalStateException.class,
                () -> registry.observe("provisional:one", new Metadata()
                        .setAndLock("size", TypeRef.of(Long.class), 2048L)));
    }

    @Test
    void observeRejectsConflictingBatchWithoutPartialWrite() {
        // 期望：批量观测中任一锁定字段冲突时整批不写入，fresh 字段不残留。
        FileRecordRegistry registry = new FileRecordRegistry();
        FileRecord record = new FileRecord(
                "provisional:one",
                List.of(),
                new Metadata().setAndLock(
                        "fixed",
                        TypeRef.of(String.class),
                        "old"));
        registry.put(record);

        Metadata observations = new Metadata()
                .setAndLock("fresh", TypeRef.of(Integer.class), 7)
                .setAndLock("fixed", TypeRef.of(String.class), "new");

        Assertions.assertThrows(IllegalStateException.class,
                () -> registry.observe("provisional:one", observations));

        Metadata observed = registry.get("provisional:one").getObservedMetadata();
        Assertions.assertFalse(observed.contains("fresh"));
        Assertions.assertEquals("old",
                observed.get("fixed", TypeRef.of(String.class)).get());
    }

    @Test
    void addRefersPreservesConcurrentUpdates() {
        // 期望：并发追加时每个 refer 都保留，不因读改写竞争而丢失。
        FileRecordRegistry registry = new FileRecordRegistry();
        registry.put(new FileRecord("provisional:one"));

        IntStream.range(0, 1_000).parallel()
                .forEach(i -> registry.addRefers(
                        "provisional:one",
                        List.of(new Refer(ReferType.MEMORY, "memory:" + i))));

        Assertions.assertEquals(1_000,
                registry.get("provisional:one").getRefs().size());
    }

    @Test
    void removeRefersPreservesConcurrentUpdates() {
        // 期望：并发删除时每次删除都生效，不因读改写竞争而覆盖其他删除。
        FileRecordRegistry registry = new FileRecordRegistry();
        List<Refer> initial = IntStream.range(0, 1_000)
                .mapToObj(i -> new Refer(ReferType.MEMORY, "memory:" + i))
                .toList();
        registry.put(new FileRecord(
                "provisional:one",
                initial,
                new Metadata()));

        IntStream.range(0, 1_000).parallel()
                .forEach(i -> registry.removeRefers(
                        "provisional:one",
                        List.of(new Refer(ReferType.MEMORY, "memory:" + i))));

        Assertions.assertTrue(
                registry.get("provisional:one").getRefs().isEmpty());
    }
}
