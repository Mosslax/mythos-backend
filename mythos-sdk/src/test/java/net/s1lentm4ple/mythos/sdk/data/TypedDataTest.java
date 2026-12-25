package net.s1lentm4ple.mythos.sdk.data;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TypedDataTest {

    @Test
    void classTypeRefsUseTypeNameForEquality() {
        Assertions.assertEquals(TypeRef.of(String.class), new TypeRef<String>() {});
        Assertions.assertNotEquals(TypeRef.of(String.class), TypeRef.of(Integer.class));
    }

    @Test
    void parameterizedTypeRefsDistinguishTypeArguments() {
        Assertions.assertEquals(new TypeRef<List<String>>() {}, new TypeRef<List<String>>() {});
        Assertions.assertNotEquals(new TypeRef<List<String>>() {}, new TypeRef<List<Integer>>() {});
    }

    @Test
    void typeRefFromStringResolvesTypeNames() {
        Assertions.assertEquals(
                new TypeRef<List<String>>() {},
                TypeRef.fromString("List<String>"));
        Assertions.assertEquals(
                new TypeRef<Map<String, List<Integer>>>() {},
                TypeRef.fromString("Map<String, List<Integer>>"));
        Assertions.assertEquals(
                TypeRef.of(String.class),
                TypeRef.fromString("String"));
        Assertions.assertEquals(
                TypeRef.of(TypeRefFromStringSample.class),
                TypeRef.fromString("TypeRefFromStringSample"));
    }

    @Test
    void typedSlotExposesTypeAndDelegatesState() {
        TypeRef<String> type = TypeRef.of(String.class);
        TypedSlot<String> slot = TypedSlot.empty(type);

        Assertions.assertEquals(type, slot.type());
        Assertions.assertEquals(Slot.Status.UNSET, slot.status());

        slot.set("value");

        Assertions.assertEquals(Slot.Status.SET, slot.status());
        Assertions.assertEquals("value", slot.get());
    }

    @Test
    void typedSlotDelegatesLockingBehavior() {
        TypedSlot<String> slot = TypedSlot.of(TypeRef.of(String.class), "value");

        slot.setAndLock("locked");

        Assertions.assertEquals(Slot.Status.LOCKED, slot.status());
        Assertions.assertTrue(slot.isLocked());
        Assertions.assertThrows(IllegalStateException.class, () -> slot.set("other"));
    }

    @Test
    void slotsSetAndGetTypedValues() {
        TypedSlotMap slots = new TypedSlotMap();

        slots.set("width", TypeRef.of(Integer.class), 1920);

        Assertions.assertEquals(1920, slots.get("width", TypeRef.of(Integer.class)).get());
        Assertions.assertEquals(Set.of("width"), slots.names());
        Assertions.assertEquals(1, slots.size());
        Assertions.assertTrue(slots.contains("width"));
    }

    @Test
    void slotsRejectTypeMismatch() {
        TypedSlotMap slots = new TypedSlotMap();
        slots.set("width", TypeRef.of(Integer.class), 1920);

        Assertions.assertThrows(IllegalArgumentException.class,
                () -> slots.set("width", TypeRef.of(String.class), "wide"));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> slots.get("width", TypeRef.of(String.class)));
    }

    @Test
    void slotsDelegateSetAndLock() {
        TypedSlotMap slots = new TypedSlotMap();

        slots.setAndLock("name", TypeRef.of(String.class), "first");

        Assertions.assertEquals(Slot.Status.LOCKED,
                slots.get("name", TypeRef.of(String.class)).status());
        Assertions.assertThrows(IllegalStateException.class,
                () -> slots.set("name", TypeRef.of(String.class), "second"));
    }

    @Test
    void updateMergesSetAndLockedEntries() {
        // 期望：SET 来源覆盖为 SET，LOCKED 来源复制为 LOCKED，已有 SET 可被覆盖。
        TypedSlotMap target = new TypedSlotMap();
        target.set("existing", TypeRef.of(Integer.class), 1);

        TypedSlotMap source = new TypedSlotMap();
        source.set("newSet", TypeRef.of(String.class), "value");
        source.setAndLock("newLocked", TypeRef.of(Long.class), 42L);
        source.set("existing", TypeRef.of(Integer.class), 2);

        target.update(source);

        Assertions.assertEquals("value",
                target.get("newSet", TypeRef.of(String.class)).get());
        Assertions.assertEquals(Slot.Status.SET,
                target.get("newSet", TypeRef.of(String.class)).status());
        Assertions.assertEquals(42L,
                target.get("newLocked", TypeRef.of(Long.class)).get());
        Assertions.assertEquals(Slot.Status.LOCKED,
                target.get("newLocked", TypeRef.of(Long.class)).status());
        Assertions.assertEquals(2,
                target.get("existing", TypeRef.of(Integer.class)).get());
    }

    @Test
    void updateRejectsLockedConflictWithoutPartialWrite() {
        // 期望：目标已锁定字段值不同时整批失败，其他新字段不能部分写入。
        TypedSlotMap target = new TypedSlotMap();
        target.setAndLock("fixed", TypeRef.of(String.class), "old");

        TypedSlotMap source = new TypedSlotMap();
        source.set("fresh", TypeRef.of(Integer.class), 7);
        source.set("fixed", TypeRef.of(String.class), "new");

        Assertions.assertThrows(IllegalStateException.class,
                () -> target.update(source));
        Assertions.assertFalse(target.contains("fresh"));
        Assertions.assertEquals("old",
                target.get("fixed", TypeRef.of(String.class)).get());
    }
}
