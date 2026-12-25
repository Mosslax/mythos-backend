package net.s1lentm4ple.mythos.runtime.file.lifecycle;

import java.time.Duration;
import java.time.Instant;
import java.util.NoSuchElementException;

import net.s1lentm4ple.mythos.runtime.file.MemoryContentStore;
import net.s1lentm4ple.mythos.runtime.file.FileRecordRegistry;
import net.s1lentm4ple.mythos.sdk.file.FileRecord;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class FileLifecycleManagerTest {

    @Test
    void reapsExpiredProvisionalRecords() {
        FileRecordRegistry registry = new FileRecordRegistry();
        registry.put(new FileRecord("provisional:old"));
        FileLifecycleManager manager = new FileLifecycleManager(
                registry,
                new MemoryContentStore(4),
                Duration.ZERO);

        Assertions.assertEquals(
                1,
                manager.reapProvisional(Instant.now().plusSeconds(1)));
        Assertions.assertNull(registry.get("provisional:old"));
    }

    @Test
    void evictsLeastRecentlyUsedMemoryEntry() {
        FileRecordRegistry registry = new FileRecordRegistry();
        MemoryContentStore store = new MemoryContentStore(4);
        store.store("memory:one", new byte[]{1});
        FileLifecycleManager manager = new FileLifecycleManager(
                registry,
                store,
                Duration.ofSeconds(10));

        Assertions.assertEquals(1, manager.evictMemory());
        Assertions.assertThrows(NoSuchElementException.class,
                () -> store.openStream("memory:one"));
    }
}
