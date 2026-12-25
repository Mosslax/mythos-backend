package net.s1lentm4ple.mythos.runtime.file.registry;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import net.s1lentm4ple.mythos.sdk.file.*;

public final class FileRecordRegistry {

    private final Map<String, FileRecord> records = new ConcurrentHashMap<>();
    private final Map<Refer, String> referOwners = new ConcurrentHashMap<>();

    public FileRecord get(String contentId) {
        return this.records.get(Objects.requireNonNull(contentId, "contentId"));
    }

    public synchronized void put(FileRecord record) {
        Objects.requireNonNull(record, "record");
        FileRecord previous = this.records.put(record.getContentId(), record);
        this.reindex(previous, record);
    }

    public synchronized boolean putIfAbsent(FileRecord record) {
        Objects.requireNonNull(record, "record");
        FileRecord previous = this.records.putIfAbsent(
                record.getContentId(),
                record);
        if (previous == null) {
            this.reindex(null, record);
        }
        return previous == null;
    }

    public synchronized FileRecord remove(String contentId) {
        FileRecord previous = this.records.remove(
                Objects.requireNonNull(contentId, "contentId"));
        if (previous != null) {
            this.reindex(previous, null);
        }
        return previous;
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

    public FileRecord findByRefer(Refer refer) {
        String contentId = this.referOwners.get(
                Objects.requireNonNull(refer, "refer"));
        return contentId == null ? null : this.get(contentId);
    }

    public synchronized void removeReferFromOtherRecords(
            Refer refer,
            String exceptContentId) {
        String owner = this.referOwners.get(
                Objects.requireNonNull(refer, "refer"));
        if (owner != null && !owner.equals(exceptContentId)) {
            this.removeRefers(owner, Set.of(refer));
        }
    }

    private FileRecord requireRecord(String contentId) {
        FileRecord record = this.get(contentId);
        if (record == null) {
            throw new IllegalArgumentException(
                    "no FileRecord registered for contentId: " + contentId);
        }
        return record;
    }

    private void reindex(FileRecord previous, FileRecord current) {
        if (previous != null) {
            previous.getRefs().forEach(this.referOwners::remove);
        }
        if (current != null) {
            current.getRefs().forEach(refer ->
                    this.referOwners.put(refer, current.getContentId()));
        }
    }
}
