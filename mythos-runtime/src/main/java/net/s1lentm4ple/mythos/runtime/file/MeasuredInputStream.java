package net.s1lentm4ple.mythos.runtime.file;

import java.io.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

import net.s1lentm4ple.mythos.sdk.file.ContentMeasurement;

public final class MeasuredInputStream extends FilterInputStream {

    @FunctionalInterface
    public interface Listener {
        void onComplete(ContentMeasurement measurement);
    }

    private final MessageDigest digest;
    private final Listener listener;
    private final AtomicBoolean completed = new AtomicBoolean();
    private long size;

    public MeasuredInputStream(InputStream input, Listener listener) {
        super(Objects.requireNonNull(input, "input"));
        this.listener = Objects.requireNonNull(listener, "listener");
        this.digest = MeasuredInputStream.sha256();
    }

    @Override
    public int read() throws IOException {
        int value = super.read();
        if (value == -1) {
            this.complete();
        } else {
            this.digest.update((byte) value);
            this.size++;
        }
        return value;
    }

    @Override
    public int read(byte[] buffer, int offset, int length) throws IOException {
        int count = super.read(buffer, offset, length);
        if (count == -1) {
            this.complete();
        } else if (count > 0) {
            this.digest.update(buffer, offset, count);
            this.size += count;
        }
        return count;
    }

    private void complete() {
        if (this.completed.compareAndSet(false, true)) {
            this.listener.onComplete(new ContentMeasurement(
                    this.size,
                    HexFormat.of().formatHex(this.digest.digest())));
        }
    }

    private static MessageDigest sha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 unavailable", exception);
        }
    }
}
