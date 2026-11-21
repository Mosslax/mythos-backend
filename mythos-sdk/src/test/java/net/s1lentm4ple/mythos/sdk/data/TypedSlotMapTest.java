package net.s1lentm4ple.mythos.sdk.data;

import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TypedSlotMapTest {

    @Test
    void setsAndGetsTypedSlots() {
        TypedSlotMap slots = new TypedSlotMap();

        slots.set("width", TypeRef.of(Integer.class), 1920);

        Assertions.assertEquals(1920, slots.get("width", TypeRef.of(Integer.class)).get());
        Assertions.assertEquals(Set.of("width"), slots.names());
        Assertions.assertEquals(1, slots.size());
        Assertions.assertTrue(slots.contains("width"));
    }

    @Test
    void rejectsTypeMismatch() {
        TypedSlotMap slots = new TypedSlotMap();
        slots.set("width", TypeRef.of(Integer.class), 1920);

        Assertions.assertThrows(IllegalArgumentException.class,
                () -> slots.set("width", TypeRef.of(String.class), "wide"));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> slots.get("width", TypeRef.of(String.class)));
    }

    @Test
    void delegatesSetAndLock() {
        TypedSlotMap slots = new TypedSlotMap();

        slots.setAndLock("name", TypeRef.of(String.class), "first");

        Assertions.assertEquals(Slot.Status.LOCKED,
                slots.get("name", TypeRef.of(String.class)).status());
        Assertions.assertThrows(IllegalStateException.class,
                () -> slots.set("name", TypeRef.of(String.class), "second"));
    }
}
