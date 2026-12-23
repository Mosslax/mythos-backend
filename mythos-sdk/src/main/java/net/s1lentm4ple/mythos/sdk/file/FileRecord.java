package net.s1lentm4ple.mythos.sdk.file;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collection;
import java.util.Objects;
import java.util.Set;

import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * Framework-managed aggregate of access paths and observed facts for one
 * {@code contentId}.
 */
@Getter
@EqualsAndHashCode(of = "contentId")
public final class FileRecord implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String contentId;
    private final Set<Refer> refs;
    private final Metadata observedMetadata;

    public FileRecord(String contentId) {
        this(contentId, Set.of(), new Metadata());
    }

    public FileRecord(
            String contentId,
            Collection<Refer> refs,
            Metadata observedMetadata) {
        this.contentId = requireContentId(contentId);
        this.refs = Set.copyOf(Objects.requireNonNull(refs, "refs"));
        this.observedMetadata = Objects.requireNonNull(observedMetadata, "observedMetadata");
    }

    private static String requireContentId(String contentId) {
        if (contentId == null || contentId.isBlank()) {
            throw new IllegalArgumentException("contentId must not be blank");
        }
        return contentId;
    }
}
