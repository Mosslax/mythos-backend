package net.s1lentm4ple.mythos.sdk.file;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;
import java.util.Set;

import net.s1lentm4ple.mythos.sdk.data.Slot;
import net.s1lentm4ple.mythos.sdk.data.TypeRef;
import net.s1lentm4ple.mythos.sdk.data.TypedSlotMap;

/**
 * File metadata backed by a shared typed slot container.
 */
public class Metadata implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final TypedSlotMap values = new TypedSlotMap();

    public <T> Slot<T> get(String name, TypeRef<T> type) {
        return this.values.get(name, type);
    }

    public <T> Metadata set(String name, TypeRef<T> type, T value) {
        this.values.set(name, type, value);
        return this;
    }

    public <T> Metadata setAndLock(String name, TypeRef<T> type, T value) {
        this.values.setAndLock(name, type, value);
        return this;
    }

    public Metadata update(Metadata other) {
        this.values.update(Objects.requireNonNull(other, "other").values);
        return this;
    }

    public boolean contains(String name) {
        return this.values.contains(name);
    }

    public Set<String> names() {
        return this.values.names();
    }

    public int size() {
        return this.values.size();
    }

    public boolean isEmpty() {
        return this.values.isEmpty();
    }
}
