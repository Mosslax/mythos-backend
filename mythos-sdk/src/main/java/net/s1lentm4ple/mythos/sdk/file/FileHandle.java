package net.s1lentm4ple.mythos.sdk.file;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * A lightweight, serializable handle to a file identified by {@code contentId}.
 */
@Getter
@EqualsAndHashCode(of = "contentId")
public final class FileHandle implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String contentId;
    private final Metadata declaredMetadata;

    public FileHandle(String contentId) {
        this(contentId, new Metadata());
    }

    public FileHandle(String contentId, Metadata declaredMetadata) {
        this.contentId = requireContentId(contentId);
        this.declaredMetadata = Objects.requireNonNull(declaredMetadata, "declaredMetadata");
    }

    private static String requireContentId(String contentId) {
        if (contentId == null || contentId.isBlank()) {
            throw new IllegalArgumentException("contentId must not be blank");
        }
        return contentId;
    }
}
