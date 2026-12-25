package net.s1lentm4ple.mythos.runtime.file;

import java.io.InputStream;
import java.util.Objects;
import java.util.Set;

import net.s1lentm4ple.mythos.runtime.file.registry.FileRecordRegistry;
import net.s1lentm4ple.mythos.runtime.file.resolver.ContentResolverDispatcher;
import net.s1lentm4ple.mythos.runtime.file.resolver.ResolvedContent;
import net.s1lentm4ple.mythos.sdk.file.FileAccess;
import net.s1lentm4ple.mythos.sdk.file.FileHandle;
import net.s1lentm4ple.mythos.sdk.file.FileRecord;
import net.s1lentm4ple.mythos.sdk.file.Refer;

public final class RuntimeFileAccess implements FileAccess {

    private final FileRecordRegistry recordRegistry;
    private final ContentResolverDispatcher resolverDispatcher;
    private final ContentPromoter contentPromoter;

    public RuntimeFileAccess(
            FileRecordRegistry recordRegistry,
            ContentResolverDispatcher resolverDispatcher) {
        this.recordRegistry = Objects.requireNonNull(recordRegistry, "recordRegistry");
        this.resolverDispatcher = Objects.requireNonNull(resolverDispatcher, "resolverDispatcher");
        this.contentPromoter = new ContentPromoter(this.recordRegistry);
    }

    @Override
    public InputStream getContent(FileHandle handle) {
        Objects.requireNonNull(handle, "handle");
        FileRecord record = this.requireRecord(handle.getContentId());
        ResolvedContent resolved = this.resolverDispatcher.resolve(record);
        return new MeasuredInputStream(
                resolved.content(),
                (size, digestHex) -> this.contentPromoter.complete(
                        handle,
                        record,
                        resolved.refer(),
                        size,
                        digestHex));
    }

    @Override
    public Set<Refer> getRefers(String contentId) {
        FileRecord record = this.requireRecord(contentId);
        return Set.copyOf(record.getRefs());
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
