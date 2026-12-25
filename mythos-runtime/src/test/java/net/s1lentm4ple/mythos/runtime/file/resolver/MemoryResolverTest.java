package net.s1lentm4ple.mythos.runtime.file.resolver;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;

import net.s1lentm4ple.mythos.runtime.file.MemoryContentStore;
import net.s1lentm4ple.mythos.sdk.file.Refer;
import net.s1lentm4ple.mythos.sdk.file.ReferType;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MemoryResolverTest {

    @Test
    void storesAndResolvesMemoryRefer() throws IOException {
        MemoryContentStore store = new MemoryContentStore(16);
        MemoryResolver resolver = new MemoryResolver(store);
        Refer refer = store.store(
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
        MemoryContentStore store = new MemoryContentStore(4);
        MemoryResolver resolver = new MemoryResolver(store);

        Assertions.assertThrows(IllegalArgumentException.class,
                () -> store.store(
                        "memory:large",
                        "12345".getBytes(StandardCharsets.UTF_8)));
        Assertions.assertThrows(NoSuchElementException.class,
                () -> resolver.resolve(new Refer(ReferType.MEMORY, "memory:large")));
    }

    @Test
    void rejectsDuplicateMemoryKey() {
        MemoryContentStore store = new MemoryContentStore(16);
        store.store("memory:one", new byte[]{1});

        Assertions.assertThrows(IllegalStateException.class,
                () -> store.store("memory:one", new byte[]{2}));
    }

    @Test
    void rejectsUnsupportedOrMissingRefer() {
        MemoryResolver resolver = new MemoryResolver(new MemoryContentStore(16));
        Refer url = new Refer(ReferType.URL, "https://example.test/a");

        Assertions.assertFalse(resolver.supports(url));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> resolver.resolve(url));
        Assertions.assertThrows(NoSuchElementException.class,
                () -> resolver.resolve(
                        new Refer(ReferType.MEMORY, "memory:missing")));
    }
}
