package net.s1lentm4ple.mythos.sdk.data;

import java.io.Serial;
import java.io.Serializable;
import java.util.concurrent.atomic.AtomicReference;

/**
 * A thread-safe value container with three states: {@link Status#UNSET},
 * {@link Status#SET}, and {@link Status#LOCKED}.
 *
 * <p>{@code SET} may hold a non-null value or {@code null}. {@code LOCKED}
 * means a value has been set and the slot rejects further writes.</p>
 *
 * @param <T> value type
 */
public final class Slot<T> implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    public enum Status { UNSET, SET, LOCKED }

    private record State<T>(Status status, T value) implements Serializable {
    }

    private final AtomicReference<State<T>> state =
            new AtomicReference<>(new State<>(Status.UNSET, null));

    private Slot() {
    }

    private Slot(T value) {
        this.state.set(new State<>(Status.SET, value));
    }

    public static <T> Slot<T> empty() {
        return new Slot<>();
    }

    public static <T> Slot<T> of(T value) {
        return new Slot<>(value);
    }

    public Status status() {
        return this.state.get().status();
    }

    public boolean isSet() {
        return this.state.get().status() != Status.UNSET;
    }

    public boolean isNull() {
        State<T> current = this.state.get();
        return current.status() != Status.UNSET && current.value() == null;
    }

    public boolean isLocked() {
        return this.state.get().status() == Status.LOCKED;
    }

    /**
     * Returns the value, or {@code null} when the slot is set to {@code null}.
     *
     * @throws IllegalStateException when the slot is unset
     */
    public T get() {
        State<T> current = this.state.get();
        if (current.status() == Status.UNSET) {
            throw new IllegalStateException("slot is unset");
        }
        return current.value();
    }

    public T getOrDefault(T fallback) {
        State<T> current = this.state.get();
        return current.status() == Status.UNSET ? fallback : current.value();
    }

    /**
     * Sets the value while keeping the slot unlocked.
     *
     * @throws IllegalStateException when the slot is locked
     */
    public void set(T value) {
        while (true) {
            State<T> current = this.state.get();
            if (current.status() == Status.LOCKED) {
                throw new IllegalStateException("slot is locked");
            }
            State<T> next = new State<>(Status.SET, value);
            if (this.state.compareAndSet(current, next)) {
                return;
            }
        }
    }

    /**
     * Atomically sets the value and locks the slot.
     *
     * @throws IllegalStateException when the slot is already locked
     */
    public void setAndLock(T value) {
        while (true) {
            State<T> current = this.state.get();
            if (current.status() == Status.LOCKED) {
                throw new IllegalStateException("slot is locked");
            }
            State<T> next = new State<>(Status.LOCKED, value);
            if (this.state.compareAndSet(current, next)) {
                return;
            }
        }
    }

    /**
     * Locks a slot that already has a value. Idempotent when already locked.
     *
     * @throws IllegalStateException when the slot is unset
     */
    public void lock() {
        while (true) {
            State<T> current = this.state.get();
            if (current.status() == Status.LOCKED) {
                return;
            }
            if (current.status() == Status.UNSET) {
                throw new IllegalStateException("cannot lock an unset slot");
            }
            State<T> next = new State<>(Status.LOCKED, current.value());
            if (this.state.compareAndSet(current, next)) {
                return;
            }
        }
    }

    /**
     * Unlocks the slot without changing its value state. Idempotent.
     *
     * <p>Intended for framework and deserialization use. Calling it on a slot
     * that is meant to be write-once breaks that guarantee.</p>
     */
    public void unlock() {
        while (true) {
            State<T> current = this.state.get();
            if (current.status() != Status.LOCKED) {
                return;
            }
            State<T> next = new State<>(Status.SET, current.value());
            if (this.state.compareAndSet(current, next)) {
                return;
            }
        }
    }

    /**
     * Returns a set slot to the unset state. Idempotent when already unset.
     *
     * <p>Intended for framework and deserialization use. A locked slot is not
     * modified; unlock it explicitly before calling this method.</p>
     *
     * @throws IllegalStateException when the slot is locked
     */
    public void unset() {
        while (true) {
            State<T> current = this.state.get();
            if (current.status() == Status.UNSET) {
                return;
            }
            if (current.status() == Status.LOCKED) {
                throw new IllegalStateException("slot is locked");
            }
            State<T> next = new State<>(Status.UNSET, null);
            if (this.state.compareAndSet(current, next)) {
                return;
            }
        }
    }
}
