package net.s1lentm4ple.mythos.runtime.file;

import java.util.Objects;

import net.s1lentm4ple.mythos.runtime.file.registry.FileRecordRegistry;
import net.s1lentm4ple.mythos.sdk.data.TypeRef;
import net.s1lentm4ple.mythos.sdk.file.*;

public final class ContentPromoter {

    private final FileRecordRegistry recordRegistry;

    public ContentPromoter(FileRecordRegistry recordRegistry) {
        this.recordRegistry = Objects.requireNonNull(recordRegistry, "recordRegistry");
    }

    public void complete(
            FileHandle handle,
            FileRecord record,
            Refer refer,
            ContentMeasurement measurement) {
        ContentAssertion assertion = Objects.requireNonNull(refer, "refer")
                .getAssertion();
        if (assertion != null) {
            assertion.validate(measurement);
        }

        record.getObservedMetadata().update(new Metadata()
                .setAndLock("size", TypeRef.of(Long.class), measurement.size())
                .setAndLock(
                        "digest",
                        TypeRef.of(String.class),
                        measurement.digestHex()));

        if (!ContentIdUtils.isProvisional(record.getContentId())) {
            return;
        }

        String canonicalId = ContentIdUtils.canonical(
                measurement.digestHex(),
                measurement.size());
        this.recordRegistry.put(new FileRecord(
                canonicalId,
                record.getRefs(),
                record.getObservedMetadata()));
        this.recordRegistry.remove(record.getContentId());
        handle.setContentId(canonicalId);
    }

}
