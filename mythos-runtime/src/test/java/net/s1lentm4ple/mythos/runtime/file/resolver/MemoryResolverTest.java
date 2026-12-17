package net.s1lentm4ple.mythos.runtime.file.resolver;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;

import net.s1lentm4ple.mythos.sdk.file.Refer;
import net.s1lentm4ple.mythos.sdk.file.ReferType;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MemoryResolverTest {

    @Test
    void storesAndResolvesMemoryRefer() throws IOException {
        MemoryResolver resolver = new MemoryResolver(16);
        Refer refer = resolver.store(
                "memory:one",
                "hello".getBytes(StandardCharsets.UTF_8));

        Assertions.assertEquals(ReferType.MEMORY, refer.getType());
        Assertions.assertTrue(resolver.supports(refer));
        try (InputStream content = resolver.resolve(refer)) {
            Assertions.assertEquals(
                    "hello",
                    new String(content.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    @Test
    void rejectsOversizedContentBeforeCreatingRefer() {
        MemoryResolver resolver = new MemoryResolver(4);

        Assertions.assertThrows(IllegalArgumentException.class,
                () -> resolver.store(
                        "memory:large",
                        "12345".getBytes(StandardCharsets.UTF_8)));
        Assertions.assertThrows(NoSuchElementException.class,
                () -> resolver.resolve(new Refer(ReferType.MEMORY, "memory:large")));
    }

    @Test
    void rejectsDuplicateMemoryKey() {
        MemoryResolver resolver = new MemoryResolver(16);
        resolver.store("memory:one", new byte[]{1});

        Assertions.assertThrows(IllegalStateException.class,
                () -> resolver.store("memory:one", new byte[]{2}));
    }

    @Test
    void rejectsUnsupportedOrMissingRefer() {
        MemoryResolver resolver = new MemoryResolver(16);
        Refer url = new Refer(ReferType.URL, "https://example.test/a");

        Assertions.assertFalse(resolver.supports(url));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> resolver.resolve(url));
        Assertions.assertThrows(NoSuchElementException.class,
                () -> resolver.resolve(
                        new Refer(ReferType.MEMORY, "memory:missing")));
    }
}
