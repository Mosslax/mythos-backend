package net.s1lentm4ple.mythos.sdk.file;

import java.util.Set;

import net.s1lentm4ple.mythos.sdk.data.TypeRef;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MetadataTest {

    @Test
    void delegatesToTypedSlotMap() {
        Metadata metadata = new Metadata();

        metadata.set("width", TypeRef.of(Integer.class), 1920);

        Assertions.assertEquals(1920, metadata.get("width", TypeRef.of(Integer.class)).get());
        Assertions.assertEquals(Set.of("width"), metadata.names());
        Assertions.assertEquals(1, metadata.size());
        Assertions.assertTrue(metadata.contains("width"));
    }

    @Test
    void supportsFluentWrites() {
        Metadata metadata = new Metadata();

        Assertions.assertSame(metadata,
                metadata.set("width", TypeRef.of(Integer.class), 1920));
        Assertions.assertSame(metadata,
                metadata.setAndLock("name", TypeRef.of(String.class), "mythos"));
    }

    @Test
    void supportsFluentUpdate() {
        Metadata target = new Metadata();
        Metadata source = new Metadata()
                .set("size", TypeRef.of(Long.class), 1024L);

        Assertions.assertSame(target, target.update(source));
        Assertions.assertEquals(1024L,
                target.get("size", TypeRef.of(Long.class)).get());
    }
}
