package net.s1lentm4ple.mythos.runtime.file.writer;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import net.s1lentm4ple.mythos.runtime.file.MeasuredInputStream;
import net.s1lentm4ple.mythos.runtime.file.registry.FileRecordRegistry;
import net.s1lentm4ple.mythos.sdk.data.TypeRef;
import net.s1lentm4ple.mythos.sdk.file.ContentIdUtils;
import net.s1lentm4ple.mythos.sdk.file.ContentMeasurement;
import net.s1lentm4ple.mythos.sdk.file.FileHandle;
import net.s1lentm4ple.mythos.sdk.file.FileRecord;
import net.s1lentm4ple.mythos.sdk.file.Metadata;
import net.s1lentm4ple.mythos.sdk.file.Refer;

public final class FileMaterializer {

    private final List<ReferWriter> writers;
    private final FileRecordRegistry recordRegistry;

    public FileMaterializer(
            List<ReferWriter> writers,
            FileRecordRegistry recordRegistry) {
        this.writers = List.copyOf(Objects.requireNonNull(writers, "writers"));
        this.recordRegistry = Objects.requireNonNull(recordRegistry, "recordRegistry");
    }

    public FileHandle materialize(
            WriteRequest request,
            InputStream content) throws IOException {
        ReferWriter writer = this.select(Objects.requireNonNull(request, "request"));
        Objects.requireNonNull(content, "content");

        AtomicReference<ContentMeasurement> measurementRef = new AtomicReference<>();
        MeasuredInputStream measured = new MeasuredInputStream(
                content,
                measurementRef::set);

        Refer refer = writer.write(request, measured);
        ContentMeasurement measurement = measurementRef.get();
        if (measurement == null) {
            throw new IllegalStateException("writer did not consume content");
        }

        String contentId = ContentIdUtils.canonical(
                measurement.digestHex(),
                measurement.size());
        this.recordRegistry.put(new FileRecord(
                contentId,
                Set.of(refer),
                new Metadata()
                        .setAndLock("size", TypeRef.of(Long.class), measurement.size())
                        .setAndLock(
                                "digest",
                                TypeRef.of(String.class),
                                measurement.digestHex())));
        return new FileHandle(contentId);
    }

    private ReferWriter select(WriteRequest request) {
        return this.writers.stream()
                .filter(writer -> writer.supports(request))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "no writer for type: " + request.type()));
    }
}
