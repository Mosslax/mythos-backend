package net.s1lentm4ple.mythos.sdk.data;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TypeRefTest {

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
}
