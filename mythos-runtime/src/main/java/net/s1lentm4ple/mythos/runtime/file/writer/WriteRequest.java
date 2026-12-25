package net.s1lentm4ple.mythos.runtime.file.writer;

import java.util.Objects;

import net.s1lentm4ple.mythos.sdk.file.Metadata;
import net.s1lentm4ple.mythos.sdk.file.ReferType;

public record WriteRequest(ReferType type, String url, Metadata hints) {

    public WriteRequest {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(url, "url");
        Objects.requireNonNull(hints, "hints");
        if (url.isBlank()) {
            throw new IllegalArgumentException("url must not be blank");
        }
    }

    public WriteRequest(ReferType type, String url) {
        this(type, url, new Metadata());
    }
}
