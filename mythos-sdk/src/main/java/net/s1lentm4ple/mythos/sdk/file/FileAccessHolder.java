package net.s1lentm4ple.mythos.sdk.file;

import java.util.Objects;

/**
 * Static registration point for the framework-provided {@link FileAccess}.
 */
public final class FileAccessHolder {
    private static volatile FileAccess access;

    private FileAccessHolder() {
    }

    public static void set(FileAccess access) {
        FileAccessHolder.access = Objects.requireNonNull(access, "access");
    }

    public static FileAccess get() {
        FileAccess current = FileAccessHolder.access;
        if (current == null) {
            throw new IllegalStateException("no FileAccess registered");
        }
        return current;
    }

    public static void clear() {
        FileAccessHolder.access = null;
    }
}
