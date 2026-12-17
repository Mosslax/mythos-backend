package net.s1lentm4ple.mythos.runtime.file;

import java.io.InputStream;
import java.util.List;
import java.util.Objects;

import net.s1lentm4ple.mythos.runtime.file.registry.FileRecordRegistry;
import net.s1lentm4ple.mythos.runtime.file.resolver.ContentResolverDispatcher;
import net.s1lentm4ple.mythos.sdk.file.FileAccess;
import net.s1lentm4ple.mythos.sdk.file.FileRecord;
import net.s1lentm4ple.mythos.sdk.file.Refer;

public final class RuntimeFileAccess implements FileAccess {

    private final FileRecordRegistry recordRegistry;
    private final ContentResolverDispatcher resolverDispatcher;

    public RuntimeFileAccess(
            FileRecordRegistry recordRegistry,
            ContentResolverDispatcher resolverDispatcher) {
        this.recordRegistry = Objects.requireNonNull(recordRegistry, "recordRegistry");
        this.resolverDispatcher = Objects.requireNonNull(resolverDispatcher, "resolverDispatcher");
    }

    @Override
    public InputStream getContent(String contentId) {
        FileRecord record = this.requireRecord(contentId);
        return Objects.requireNonNull(
                this.resolverDispatcher.resolve(record),
                "ContentResolverDispatcher returned null content");
    }

    @Override
    public List<Refer> getRefers(String contentId) {
        FileRecord record = this.requireRecord(contentId);
        return List.copyOf(record.getRefs());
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
