package net.s1lentm4ple.mythos.runtime.file.writer;

import java.util.Objects;

import net.s1lentm4ple.mythos.sdk.file.Metadata;
import net.s1lentm4ple.mythos.sdk.file.ReferType;

public record WriteRequest(
        ReferType type,
        String url,
        Metadata hints,
        WritePolicy policy) {

    public WriteRequest {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(url, "url");
        Objects.requireNonNull(hints, "hints");
        Objects.requireNonNull(policy, "policy");
        if (url.isBlank()) {
            throw new IllegalArgumentException("url must not be blank");
        }
    }

    public WriteRequest(ReferType type, String url) {
        this(type, url, new Metadata(), WritePolicy.FAIL_IF_EXISTS);
    }

    public WriteRequest(ReferType type, String url, WritePolicy policy) {
        this(type, url, new Metadata(), policy);
    }
}
