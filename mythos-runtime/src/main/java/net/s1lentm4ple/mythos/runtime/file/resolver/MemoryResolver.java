package net.s1lentm4ple.mythos.runtime.file.resolver;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import net.s1lentm4ple.mythos.sdk.file.Refer;
import net.s1lentm4ple.mythos.sdk.file.ReferType;

public final class MemoryResolver implements ReferResolver {

    private final long maxEntryBytes;
    private final Map<String, byte[]> entries = new ConcurrentHashMap<>();

    public MemoryResolver(long maxEntryBytes) {
        if (maxEntryBytes <= 0) {
            throw new IllegalArgumentException("maxEntryBytes must be positive");
        }
        this.maxEntryBytes = maxEntryBytes;
    }

    public Refer store(String key, byte[] content) {
        String normalizedKey = MemoryResolver.requireKey(key);
        Objects.requireNonNull(content, "content");
        if (content.length > this.maxEntryBytes) {
            throw new IllegalArgumentException(
                    "memory content size " + content.length
                            + " exceeds limit " + this.maxEntryBytes);
        }
        if (this.entries.putIfAbsent(normalizedKey, content.clone()) != null) {
            throw new IllegalStateException(
                    "memory refer already exists: " + normalizedKey);
        }
        return new Refer(ReferType.MEMORY, normalizedKey);
    }

    @Override
    public boolean supports(Refer refer) {
        return Objects.requireNonNull(refer, "refer").getType() == ReferType.MEMORY;
    }

    @Override
    public InputStream resolve(Refer refer) {
        Objects.requireNonNull(refer, "refer");
        if (!this.supports(refer)) {
            throw new IllegalArgumentException(
                    "unsupported refer type: " + refer.getType());
        }
        byte[] content = this.entries.get(refer.getUrl());
        if (content == null) {
            throw new NoSuchElementException(
                    "unknown memory refer: " + refer.getUrl());
        }
        return new ByteArrayInputStream(content);
    }

    private static String requireKey(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("memory key must not be blank");
        }
        return key;
    }
}
