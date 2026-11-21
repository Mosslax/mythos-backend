package net.s1lentm4ple.mythos.sdk.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

class TypeRefTest {

    @Test
    void classTypeRefsUseTypeNameForEquality() {
        assertEquals(TypeRef.of(String.class), new TypeRef<String>() {});
        assertNotEquals(TypeRef.of(String.class), TypeRef.of(Integer.class));
    }

    @Test
    void parameterizedTypeRefsDistinguishTypeArguments() {
        assertEquals(new TypeRef<List<String>>() {}, new TypeRef<List<String>>() {});
        assertNotEquals(new TypeRef<List<String>>() {}, new TypeRef<List<Integer>>() {});
    }
}
