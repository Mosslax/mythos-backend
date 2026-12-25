package net.s1lentm4ple.mythos.sdk.file;

import java.util.Objects;

public record ContentMeasurement(long size, String digestHex) {

    public ContentMeasurement {
        Objects.requireNonNull(digestHex, "digestHex");
        if (size < 0) {
            throw new IllegalArgumentException("size must be non-negative");
        }
    }
}
