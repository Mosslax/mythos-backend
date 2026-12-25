package net.s1lentm4ple.mythos.runtime.file;

import java.util.Objects;

import net.s1lentm4ple.mythos.runtime.file.registry.FileRecordRegistry;
import net.s1lentm4ple.mythos.sdk.data.TypeRef;
import net.s1lentm4ple.mythos.sdk.file.ContentAssertion;
import net.s1lentm4ple.mythos.sdk.file.ContentIdUtils;
import net.s1lentm4ple.mythos.sdk.file.FileHandle;
import net.s1lentm4ple.mythos.sdk.file.FileRecord;
import net.s1lentm4ple.mythos.sdk.file.Metadata;
import net.s1lentm4ple.mythos.sdk.file.Refer;

public final class ContentPromoter {

    private final FileRecordRegistry recordRegistry;

    public ContentPromoter(FileRecordRegistry recordRegistry) {
        this.recordRegistry = Objects.requireNonNull(recordRegistry, "recordRegistry");
    }

    public void complete(
            FileHandle handle,
            FileRecord record,
            Refer refer,
            long size,
            String digestHex) {
        this.validate(Objects.requireNonNull(refer, "refer"), size, digestHex);

        record.getObservedMetadata().update(new Metadata()
                .setAndLock("size", TypeRef.of(Long.class), size)
                .setAndLock("digest", TypeRef.of(String.class), digestHex));

        if (!ContentIdUtils.isProvisional(record.getContentId())) {
            return;
        }

        String canonicalId = ContentIdUtils.canonical(digestHex, size);
        this.recordRegistry.put(new FileRecord(
                canonicalId,
                record.getRefs(),
                record.getObservedMetadata()));
        this.recordRegistry.remove(record.getContentId());
        handle.setContentId(canonicalId);
    }

    private void validate(Refer refer, long size, String digestHex) {
        ContentAssertion assertion = refer.getAssertion();
        if (assertion == null) {
            return;
        }
        if (assertion.getSize() != null && assertion.getSize() != size) {
            throw new IllegalStateException(
                    "content size does not match assertion");
        }
        if (assertion.getDigest() != null
                && !assertion.getDigest().equalsIgnoreCase(digestHex)) {
            throw new IllegalStateException(
                    "content digest does not match assertion");
        }
    }
}
