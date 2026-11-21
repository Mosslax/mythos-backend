package net.s1lentm4ple.mythos.sdk.data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A name-indexed collection of {@link TypedSlot}s with type-safe access.
 *
 * <p>The first write to a name fixes its value type. Later reads and writes
 * must pass a matching {@link TypeRef}.</p>
 */
public final class TypedSlotMap implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final Map<String, TypedSlot<?>> entries = new ConcurrentHashMap<>();

    public <T> Slot<T> get(String name, TypeRef<T> type) {
        TypedSlot<?> entry = entries.get(requireName(name));
        Objects.requireNonNull(type, "type");
        if (entry == null) {
            return null;
        }
        if (!entry.type().equals(type)) {
            throw typeMismatch(name, entry.type(), type);
        }

        @SuppressWarnings("unchecked")
        Slot<T> slot = (Slot<T>) entry.slot();
        return slot;
    }

    public <T> void set(String name, TypeRef<T> type, T value) {
        slotForWrite(name, type).set(value);
    }

    public <T> void setAndLock(String name, TypeRef<T> type, T value) {
        slotForWrite(name, type).setAndLock(value);
    }

    public boolean contains(String name) {
        return entries.containsKey(requireName(name));
    }

    public Set<String> names() {
        return Set.copyOf(entries.keySet());
    }

    public int size() {
        return entries.size();
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    private <T> Slot<T> slotForWrite(String name, TypeRef<T> type) {
        String key = requireName(name);
        Objects.requireNonNull(type, "type");

        TypedSlot<?> entry = entries.computeIfAbsent(
                key, ignored -> TypedSlot.empty(type));
        if (!entry.type().equals(type)) {
            throw typeMismatch(key, entry.type(), type);
        }

        @SuppressWarnings("unchecked")
        Slot<T> slot = (Slot<T>) entry.slot();
        return slot;
    }

    private static String requireName(String name) {
        return Objects.requireNonNull(name, "name");
    }

    private static IllegalArgumentException typeMismatch(
            String name,
            TypeRef<?> declared,
            TypeRef<?> requested) {
        return new IllegalArgumentException(
                "field '" + name + "' is " + declared
                        + ", not " + requested);
    }
}
