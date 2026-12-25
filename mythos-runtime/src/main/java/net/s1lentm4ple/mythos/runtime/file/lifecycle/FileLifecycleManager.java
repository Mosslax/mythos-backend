package net.s1lentm4ple.mythos.runtime.file.lifecycle;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Set;

import net.s1lentm4ple.mythos.runtime.file.MemoryContentStore;
import net.s1lentm4ple.mythos.runtime.file.FileRecordRegistry;

public final class FileLifecycleManager {

    private final FileRecordRegistry recordRegistry;
    private final MemoryContentStore memoryContentStore;
    private final Duration provisionalTtl;

    public FileLifecycleManager(
            FileRecordRegistry recordRegistry,
            MemoryContentStore memoryContentStore,
            Duration provisionalTtl) {
        this.recordRegistry = Objects.requireNonNull(
                recordRegistry,
                "recordRegistry");
        this.memoryContentStore = Objects.requireNonNull(
                memoryContentStore,
                "memoryContentStore");
        this.provisionalTtl = Objects.requireNonNull(
                provisionalTtl,
                "provisionalTtl");
    }

    public int reapProvisional(Instant now) {
        Set<String> expired = this.recordRegistry.provisionalIdsBefore(
                Objects.requireNonNull(now, "now").minus(this.provisionalTtl));
        expired.forEach(this.recordRegistry::remove);
        return expired.size();
    }

    public int evictMemory() {
        return this.memoryContentStore.evictLeastRecentlyUsed();
    }

    public int run(Instant now) {
        return this.reapProvisional(now) + this.evictMemory();
    }
}
