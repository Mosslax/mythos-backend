package net.s1lentm4ple.mythos.sdk.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

class TypedSlotMapTest {

    @Test
    void setsAndGetsTypedSlots() {
        TypedSlotMap slots = new TypedSlotMap();

        slots.set("width", TypeRef.of(Integer.class), 1920);

        assertEquals(1920, slots.get("width", TypeRef.of(Integer.class)).get());
        assertEquals(Set.of("width"), slots.names());
        assertEquals(1, slots.size());
        assertTrue(slots.contains("width"));
    }

    @Test
    void rejectsTypeMismatch() {
        TypedSlotMap slots = new TypedSlotMap();
        slots.set("width", TypeRef.of(Integer.class), 1920);

        assertThrows(IllegalArgumentException.class,
                () -> slots.set("width", TypeRef.of(String.class), "wide"));
        assertThrows(IllegalArgumentException.class,
                () -> slots.get("width", TypeRef.of(String.class)));
    }

    @Test
    void delegatesSetAndLock() {
        TypedSlotMap slots = new TypedSlotMap();

        slots.setAndLock("name", TypeRef.of(String.class), "first");

        assertEquals(Slot.Status.LOCKED,
                slots.get("name", TypeRef.of(String.class)).status());
        assertThrows(IllegalStateException.class,
                () -> slots.set("name", TypeRef.of(String.class), "second"));
    }
}
