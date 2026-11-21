package net.s1lentm4ple.mythos.sdk.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TypedSlotTest {

    @Test
    void exposesTypeAndDelegatesSlotState() {
        TypeRef<String> type = TypeRef.of(String.class);
        TypedSlot<String> slot = TypedSlot.empty(type);

        assertEquals(type, slot.type());
        assertEquals(Slot.Status.UNSET, slot.status());

        slot.set("value");

        assertEquals(Slot.Status.SET, slot.status());
        assertEquals("value", slot.get());
    }

    @Test
    void delegatesLockingBehavior() {
        TypedSlot<String> slot = TypedSlot.of(TypeRef.of(String.class), "value");

        slot.setAndLock("locked");

        assertEquals(Slot.Status.LOCKED, slot.status());
        assertTrue(slot.isLocked());
        assertThrows(IllegalStateException.class, () -> slot.set("other"));
    }
}
