package net.s1lentm4ple.mythos.runtime.file;

import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import net.s1lentm4ple.mythos.sdk.file.Refer;
import net.s1lentm4ple.mythos.sdk.file.ReferType;

public final class MemoryContentStore {

    private final long maxEntryBytes;
    private final Map<String, byte[]> entries = new ConcurrentHashMap<>();

    public MemoryContentStore(long maxEntryBytes) {
        if (maxEntryBytes <= 0) {
            throw new IllegalArgumentException("maxEntryBytes must be positive");
        }
        this.maxEntryBytes = maxEntryBytes;
    }

    public Refer store(String key, byte[] content) {
        return this.store(key, content, false);
    }

    public Refer store(String key, byte[] content, boolean overwrite) {
        String normalizedKey = MemoryContentStore.requireKey(key);
        Objects.requireNonNull(content, "content");
        if (content.length > this.maxEntryBytes) {
            throw new IllegalArgumentException(
                    "memory content size " + content.length
                            + " exceeds limit " + this.maxEntryBytes);
        }
        byte[] stored = content.clone();
        if (overwrite) {
            this.entries.put(normalizedKey, stored);
        } else if (this.entries.putIfAbsent(normalizedKey, stored) != null) {
            throw new IllegalStateException(
                    "memory refer already exists: " + normalizedKey);
        }
        return new Refer(ReferType.MEMORY, normalizedKey);
    }

    public Refer store(String key, InputStream content) throws IOException {
        return this.store(key, content, false);
    }

    public Refer store(
            String key,
            InputStream content,
            boolean overwrite) throws IOException {
        String normalizedKey = MemoryContentStore.requireKey(key);
        Objects.requireNonNull(content, "content");

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        long total = 0;
        int read;
        while ((read = content.read(chunk)) != -1) {
            total += read;
            if (total > this.maxEntryBytes) {
                throw new IllegalArgumentException(
                        "memory content size exceeds limit " + this.maxEntryBytes);
            }
            buffer.write(chunk, 0, read);
        }
        return this.store(normalizedKey, buffer.toByteArray(), overwrite);
    }

    public InputStream openStream(String key) {
        byte[] content = this.entries.get(MemoryContentStore.requireKey(key));
        if (content == null) {
            throw new NoSuchElementException("unknown memory refer: " + key);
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
