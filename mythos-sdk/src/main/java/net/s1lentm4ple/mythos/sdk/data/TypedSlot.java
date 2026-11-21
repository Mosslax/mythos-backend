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
        return type;
    }

    public Slot<T> slot() {
        return slot;
    }

    public Slot.Status status() {
        return slot.status();
    }

    public boolean isSet() {
        return slot.isSet();
    }

    public boolean isNull() {
        return slot.isNull();
    }

    public boolean isLocked() {
        return slot.isLocked();
    }

    public T get() {
        return slot.get();
    }

    public T getOrDefault(T fallback) {
        return slot.getOrDefault(fallback);
    }

    public void set(T value) {
        slot.set(value);
    }

    public void setAndLock(T value) {
        slot.setAndLock(value);
    }

    public void lock() {
        slot.lock();
    }

    public void unlock() {
        slot.unlock();
    }

    public void unset() {
        slot.unset();
    }
}
