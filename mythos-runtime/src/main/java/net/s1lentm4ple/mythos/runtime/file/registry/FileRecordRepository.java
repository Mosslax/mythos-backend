package net.s1lentm4ple.mythos.runtime.file.registry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import net.s1lentm4ple.mythos.sdk.file.FileRecord;
import net.s1lentm4ple.mythos.sdk.file.Metadata;
import net.s1lentm4ple.mythos.sdk.file.Refer;

public final class FileRecordRepository {

    private final FileRecordRegistry recordRegistry;

    public FileRecordRepository(FileRecordRegistry recordRegistry) {
        this.recordRegistry = Objects.requireNonNull(recordRegistry, "recordRegistry");
    }

    public synchronized void addRefers(String contentId, Collection<Refer> refers) {
        List<Refer> additions = List.copyOf(Objects.requireNonNull(refers, "refers"));
        FileRecord current = this.requireRecord(contentId);
        if (additions.isEmpty()) {
            return;
        }

        List<Refer> updated = new ArrayList<>(current.getRefs());
        for (Refer refer : additions) {
            if (!updated.contains(refer)) {
                updated.add(refer);
            }
        }
        this.recordRegistry.put(new FileRecord(
                current.getContentId(),
                updated,
                current.getObservedMetadata()));
    }

    public synchronized void removeRefers(String contentId, Collection<Refer> refers) {
        List<Refer> removals = List.copyOf(Objects.requireNonNull(refers, "refers"));
        FileRecord current = this.requireRecord(contentId);
        if (removals.isEmpty()) {
            return;
        }

        List<Refer> updated = new ArrayList<>(current.getRefs());
        updated.removeAll(removals);
        this.recordRegistry.put(new FileRecord(
                current.getContentId(),
                updated,
                current.getObservedMetadata()));
    }

    /**
     * Merges one batch of observations into the record's observed metadata.
     *
     * <p>Observation slots should be locked with
     * {@link Metadata#setAndLock(String, net.s1lentm4ple.mythos.sdk.data.TypeRef, Object)}
     * so the merged facts are write-once.</p>
     */
    public void observe(String contentId, Metadata observations) {
        FileRecord current = this.requireRecord(contentId);
        current.getObservedMetadata().update(
                Objects.requireNonNull(observations, "observations"));
    }

    private FileRecord requireRecord(String contentId) {
        FileRecord record = this.recordRegistry.get(contentId);
        if (record == null) {
            throw new IllegalArgumentException(
                    "no FileRecord registered for contentId: " + contentId);
        }
        return record;
    }
}
