package net.s1lentm4ple.mythos.runtime.file.writer;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import net.s1lentm4ple.mythos.runtime.file.MemoryContentStore;
import net.s1lentm4ple.mythos.runtime.file.registry.FileRecordRegistry;
import net.s1lentm4ple.mythos.runtime.file.resolver.MemoryResolver;
import net.s1lentm4ple.mythos.sdk.data.TypeRef;
import net.s1lentm4ple.mythos.sdk.file.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

class FileWriterFlowTest {

    @Test
    void localFileWriterWritesAtomically(@TempDir Path tempDir) throws IOException {
        Path target = tempDir.resolve("output.bin");
        LocalFileWriter writer = new LocalFileWriter();

        Refer refer = writer.write(
                new WriteRequest(ReferType.LOCAL_FILE, target.toString()),
                new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)));

        Assertions.assertEquals(ReferType.LOCAL_FILE, refer.getType());
        Assertions.assertEquals(target.toString(), refer.getUrl());
        Assertions.assertEquals(
                "hello",
                Files.readString(target, StandardCharsets.UTF_8));
    }

    @Test
    void memoryWriterStoresAndRejectsOversized() throws IOException {
        MemoryContentStore store = new MemoryContentStore(4);
        MemoryResolver resolver = new MemoryResolver(store);
        MemoryWriter writer = new MemoryWriter(store);

        Refer refer = writer.write(
                new WriteRequest(ReferType.MEMORY, "memory:one"),
                new ByteArrayInputStream("abc".getBytes(StandardCharsets.UTF_8)));

        Assertions.assertEquals(ReferType.MEMORY, refer.getType());
        try (var content = resolver.resolve(refer)) {
            Assertions.assertEquals(
                    "abc",
                    new String(content.readAllBytes(), StandardCharsets.UTF_8));
        }

        Assertions.assertThrows(IllegalArgumentException.class,
                () -> writer.write(
                        new WriteRequest(ReferType.MEMORY, "memory:large"),
                        new ByteArrayInputStream(
                                "12345".getBytes(StandardCharsets.UTF_8))));
    }

    @Test
    void materializerRegistersCanonicalRecord(@TempDir Path tempDir)
            throws IOException {
        FileRecordRegistry registry = new FileRecordRegistry();
        FileMaterializer materializer = new FileMaterializer(
                List.of(new LocalFileWriter()),
                registry);
        byte[] content = "hello".getBytes(StandardCharsets.UTF_8);
        Path target = tempDir.resolve("materialized.bin");

        FileHandle handle = materializer.materialize(
                new WriteRequest(ReferType.LOCAL_FILE, target.toString()),
                new ByteArrayInputStream(content));

        Assertions.assertTrue(ContentIdUtils.isCanonical(handle.getContentId()));
        FileRecord record = registry.get(handle.getContentId());
        Assertions.assertNotNull(record);
        Assertions.assertEquals(
                content.length,
                record.getObservedMetadata()
                        .get("size", TypeRef.of(Long.class))
                        .get());
    }
}
