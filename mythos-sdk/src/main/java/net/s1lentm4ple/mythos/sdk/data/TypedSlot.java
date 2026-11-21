package net.s1lentm4ple.mythos.sdk.data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * A {@link Slot} paired with the runtime type of its value.
 *
 * @param <T> value type
 */
public final class TypedSlot<T> implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final TypeRef<T> type;
    private final Slot<T> slot;

    private TypedSlot(TypeRef<T> type, Slot<T> slot) {
        this.type = Objects.requireNonNull(type, "type");
        this.slot = Objects.requireNonNull(slot, "slot");
    }

    public static <T> TypedSlot<T> of(TypeRef<T> type, T value) {
        return new TypedSlot<>(type, Slot.of(value));
    }

    public static <T> TypedSlot<T> empty(TypeRef<T> type) {
        return new TypedSlot<>(type, Slot.empty());
    }

    public TypeRef<T> type() {
        return this.type;
    }

    public Slot<T> slot() {
        return this.slot;
    }

    public Slot.Status status() {
        return this.slot.status();
    }

    public boolean isSet() {
        return this.slot.isSet();
    }

    public boolean isNull() {
        return this.slot.isNull();
    }

    public boolean isLocked() {
        return this.slot.isLocked();
    }

    public T get() {
        return this.slot.get();
    }

    public T getOrDefault(T fallback) {
        return this.slot.getOrDefault(fallback);
    }

    public void set(T value) {
        this.slot.set(value);
    }

    public void setAndLock(T value) {
        this.slot.setAndLock(value);
    }

    public void lock() {
        this.slot.lock();
    }

    public void unlock() {
        this.slot.unlock();
    }

    public void unset() {
        this.slot.unset();
    }
}
