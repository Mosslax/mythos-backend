package net.s1lentm4ple.mythos.sdk.file;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * Immutable, source-level expectation used to verify a refer against the
 * content it is expected to serve.
 */
@Getter
@EqualsAndHashCode
public final class ContentAssertion implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final Long size;
    private final String digest;
    private final String version;

    public ContentAssertion(Long size, String digest, String version) {
        this.size = size;
        this.digest = normalize(digest);
        this.version = normalize(version);
        if (this.size == null && this.digest == null && this.version == null) {
            throw new IllegalArgumentException(
                    "content assertion requires at least one of size, digest, version");
        }
        if (this.size != null && this.size < 0) {
            throw new IllegalArgumentException("size must be non-negative");
        }
    }

    public void validate(ContentMeasurement measurement) {
        Objects.requireNonNull(measurement, "measurement");
        if (this.size != null && this.size != measurement.size()) {
            throw new IllegalStateException(
                    "content size does not match assertion");
        }
        if (this.digest != null
                && !this.digest.equalsIgnoreCase(measurement.digestHex())) {
            throw new IllegalStateException(
                    "content digest does not match assertion");
        }
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
