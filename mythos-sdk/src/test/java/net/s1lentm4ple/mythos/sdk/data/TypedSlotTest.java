package net.s1lentm4ple.mythos.sdk.data;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TypedSlotTest {

    @Test
    void exposesTypeAndDelegatesSlotState() {
        TypeRef<String> type = TypeRef.of(String.class);
        TypedSlot<String> slot = TypedSlot.empty(type);

        Assertions.assertEquals(type, slot.type());
        Assertions.assertEquals(Slot.Status.UNSET, slot.status());

        slot.set("value");

        Assertions.assertEquals(Slot.Status.SET, slot.status());
        Assertions.assertEquals("value", slot.get());
    }

    @Test
    void delegatesLockingBehavior() {
        TypedSlot<String> slot = TypedSlot.of(TypeRef.of(String.class), "value");

        slot.setAndLock("locked");

        Assertions.assertEquals(Slot.Status.LOCKED, slot.status());
        Assertions.assertTrue(slot.isLocked());
        Assertions.assertThrows(IllegalStateException.class, () -> slot.set("other"));
    }
}
