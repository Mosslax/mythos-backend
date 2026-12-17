package net.s1lentm4ple.mythos.runtime.file.registry;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import net.s1lentm4ple.mythos.sdk.file.FileRecord;

public final class InMemoryFileRecordRegistry implements FileRecordRegistry {

    private final Map<String, FileRecord> records = new ConcurrentHashMap<>();

    @Override
    public FileRecord get(String contentId) {
        return this.records.get(Objects.requireNonNull(contentId, "contentId"));
    }

    @Override
    public void put(FileRecord record) {
        Objects.requireNonNull(record, "record");
        this.records.put(record.getContentId(), record);
    }

    @Override
    public boolean putIfAbsent(FileRecord record) {
        Objects.requireNonNull(record, "record");
        return this.records.putIfAbsent(record.getContentId(), record) == null;
    }

    @Override
    public FileRecord remove(String contentId) {
        return this.records.remove(Objects.requireNonNull(contentId, "contentId"));
    }
}
