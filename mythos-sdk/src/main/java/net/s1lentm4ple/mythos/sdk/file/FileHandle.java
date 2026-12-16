package net.s1lentm4ple.mythos.sdk.file;

import java.io.Serial;
import java.io.Serializable;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;

import lombok.Getter;

/**
 * A lightweight, serializable handle to a file identified by {@code contentId}.
 */
@Getter
public final class FileHandle implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private volatile String contentId;
    private final Metadata declaredMetadata;

    public FileHandle(String contentId) {
        this(contentId, new Metadata());
    }

    public FileHandle(String contentId, Metadata declaredMetadata) {
        this.contentId = requireContentId(contentId);
        this.declaredMetadata = Objects.requireNonNull(declaredMetadata, "declaredMetadata");
    }

    public InputStream getContent() {
        return Objects.requireNonNull(
                FileAccessHolder.get().getContent(this.contentId),
                "FileAccess returned null content");
    }

    public List<Refer> getRefers() {
        return List.copyOf(FileAccessHolder.get().getRefers(this.contentId));
    }

    /**
     * Replaces this handle's identity. Intended for the framework when a
     * provisional id is upgraded to a canonical id.
     */
    public void setContentId(String contentId) {
        this.contentId = requireContentId(contentId);
    }

    private static String requireContentId(String contentId) {
        if (contentId == null || contentId.isBlank()) {
            throw new IllegalArgumentException("contentId must not be blank");
        }
        return contentId;
    }
}
