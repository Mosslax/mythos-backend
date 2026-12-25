package net.s1lentm4ple.mythos.runtime.file;

import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import net.s1lentm4ple.mythos.sdk.file.Refer;
import net.s1lentm4ple.mythos.sdk.file.ReferType;

public final class MemoryContentStore {

    private final long maxEntryBytes;
    private final long maxTotalBytes;
    private final Map<String, byte[]> entries = new ConcurrentHashMap<>();
    private final Map<String, Long> lastAccess = new ConcurrentHashMap<>();
    private final AtomicLong totalBytes = new AtomicLong();

    public MemoryContentStore(long maxEntryBytes) {
        this(maxEntryBytes, Long.MAX_VALUE);
    }

    public MemoryContentStore(long maxEntryBytes, long maxTotalBytes) {
        if (maxEntryBytes <= 0) {
            throw new IllegalArgumentException("maxEntryBytes must be positive");
        }
        if (maxTotalBytes < maxEntryBytes) {
            throw new IllegalArgumentException(
                    "maxTotalBytes must be >= maxEntryBytes");
        }
        this.maxEntryBytes = maxEntryBytes;
        this.maxTotalBytes = maxTotalBytes;
    }

    public Refer store(String key, byte[] content) {
        return this.store(key, content, false);
    }

    public synchronized Refer store(
            String key,
            byte[] content,
            boolean overwrite) {
        String normalizedKey = MemoryContentStore.requireKey(key);
        Objects.requireNonNull(content, "content");
        if (content.length > this.maxEntryBytes) {
            throw new IllegalArgumentException(
                    "memory content size " + content.length
                            + " exceeds limit " + this.maxEntryBytes);
        }

        if (!overwrite && this.entries.containsKey(normalizedKey)) {
            throw new IllegalStateException(
                    "memory refer already exists: " + normalizedKey);
        }

        if (overwrite) {
            byte[] previous = this.entries.get(normalizedKey);
            if (previous != null) {
                this.totalBytes.addAndGet(-previous.length);
            }
        }

        this.ensureCapacity(normalizedKey, content.length);

        byte[] stored = content.clone();
        this.entries.put(normalizedKey, stored);
        this.totalBytes.addAndGet(stored.length);
        this.lastAccess.put(normalizedKey, System.nanoTime());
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
        String normalizedKey = MemoryContentStore.requireKey(key);
        byte[] content = this.entries.get(normalizedKey);
        if (content == null) {
            throw new NoSuchElementException("unknown memory refer: " + key);
        }
        this.lastAccess.put(normalizedKey, System.nanoTime());
        return new ByteArrayInputStream(content);
    }

    public int evictLeastRecentlyUsed() {
        synchronized (this) {
            String victim = this.lastAccess.entrySet().stream()
                    .min(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse(null);
            if (victim == null) {
                return 0;
            }
            this.removeEntry(victim);
            return 1;
        }
    }

    private void ensureCapacity(String key, int length) {
        if (length > this.maxTotalBytes) {
            throw new IllegalArgumentException(
                    "memory content size exceeds total limit " + this.maxTotalBytes);
        }

        while (this.totalBytes.get() + length > this.maxTotalBytes) {
            String victim = this.leastRecentlyUsed(key);
            if (victim == null) {
                throw new IllegalArgumentException(
                        "memory total limit exceeded");
            }
            this.removeEntry(victim);
        }
    }

    private String leastRecentlyUsed(String excludingKey) {
        return this.lastAccess.entrySet().stream()
                .filter(entry -> !entry.getKey().equals(excludingKey))
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    private void removeEntry(String key) {
        byte[] previous = this.entries.remove(key);
        if (previous != null) {
            this.totalBytes.addAndGet(-previous.length);
        }
        this.lastAccess.remove(key);
    }

    private static String requireKey(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("memory key must not be blank");
        }
        return key;
    }
}
