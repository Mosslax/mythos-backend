package net.s1lentm4ple.mythos.runtime.file.resolver;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import net.s1lentm4ple.mythos.runtime.file.security.LocalPathPolicy;
import net.s1lentm4ple.mythos.sdk.file.Refer;
import net.s1lentm4ple.mythos.sdk.file.ReferType;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

class LocalFileResolverTest {

    @Test
    void resolvesLocalFileRefer(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("sample.txt");
        Files.writeString(file, "hello");
        LocalFileResolver resolver = new LocalFileResolver(
                new LocalPathPolicy(List.of(tempDir)));
        Refer refer = new Refer(ReferType.LOCAL_FILE, file.toString());

        Assertions.assertTrue(resolver.supports(refer));
        try (InputStream content = resolver.resolve(refer)) {
            Assertions.assertEquals(
                    "hello",
                    new String(content.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    @Test
    void rejectsUnsupportedReferType() {
        LocalFileResolver resolver = new LocalFileResolver(
                new LocalPathPolicy(List.of()));
        Refer refer = new Refer(ReferType.URL, "https://example.test/a");

        Assertions.assertFalse(resolver.supports(refer));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> resolver.resolve(refer));
    }

    @Test
    void failsWhenLocalFileMissing(@TempDir Path tempDir) {
        LocalFileResolver resolver = new LocalFileResolver(
                new LocalPathPolicy(List.of(tempDir)));
        Refer refer = new Refer(
                ReferType.LOCAL_FILE,
                tempDir.resolve("missing.txt").toString());

        Assertions.assertThrows(IOException.class,
                () -> resolver.resolve(refer));
    }
}
