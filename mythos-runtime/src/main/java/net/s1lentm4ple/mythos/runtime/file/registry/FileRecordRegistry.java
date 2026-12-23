package net.s1lentm4ple.mythos.runtime.file.registry;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.s1lentm4ple.mythos.sdk.file.FileRecord;
import net.s1lentm4ple.mythos.sdk.file.Metadata;
import net.s1lentm4ple.mythos.sdk.file.Refer;

public final class FileRecordRegistry {

    private final Map<String, FileRecord> records = new ConcurrentHashMap<>();

    public FileRecord get(String contentId) {
        return this.records.get(Objects.requireNonNull(contentId, "contentId"));
    }

    public void put(FileRecord record) {
        Objects.requireNonNull(record, "record");
        this.records.put(record.getContentId(), record);
    }

    public boolean putIfAbsent(FileRecord record) {
        Objects.requireNonNull(record, "record");
        return this.records.putIfAbsent(record.getContentId(), record) == null;
    }

    public FileRecord remove(String contentId) {
        return this.records.remove(Objects.requireNonNull(contentId, "contentId"));
    }

    public synchronized void addRefers(
            String contentId,
            Collection<Refer> refers) {
        Set<Refer> additions = Set.copyOf(Objects.requireNonNull(refers, "refers"));
        FileRecord current = this.requireRecord(contentId);
        if (additions.isEmpty()) {
            return;
        }

        Set<Refer> updated = new HashSet<>(current.getRefs());
        updated.addAll(additions);
        this.put(new FileRecord(
                current.getContentId(),
                updated,
                current.getObservedMetadata()));
    }

    public synchronized void removeRefers(
            String contentId,
            Collection<Refer> refers) {
        Set<Refer> removals = Set.copyOf(Objects.requireNonNull(refers, "refers"));
        FileRecord current = this.requireRecord(contentId);
        if (removals.isEmpty()) {
            return;
        }

        Set<Refer> updated = new HashSet<>(current.getRefs());
        updated.removeAll(removals);
        this.put(new FileRecord(
                current.getContentId(),
                updated,
                current.getObservedMetadata()));
    }

    public void observe(String contentId, Metadata observations) {
        FileRecord current = this.requireRecord(contentId);
        current.getObservedMetadata().update(
                Objects.requireNonNull(observations, "observations"));
    }

    private FileRecord requireRecord(String contentId) {
        FileRecord record = this.get(contentId);
        if (record == null) {
            throw new IllegalArgumentException(
                    "no FileRecord registered for contentId: " + contentId);
        }
        return record;
    }
}
