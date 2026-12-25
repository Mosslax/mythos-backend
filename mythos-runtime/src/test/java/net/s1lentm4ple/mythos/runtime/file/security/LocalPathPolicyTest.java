package net.s1lentm4ple.mythos.runtime.file.security;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LocalPathPolicyTest {

    @Test
    void resolvesAllowedPath(@TempDir Path root) {
        LocalPathPolicy policy = new LocalPathPolicy(List.of(root));

        Path resolved = policy.resolve(root.resolve("file.bin").toString());

        Assertions.assertTrue(resolved.startsWith(root.toAbsolutePath()));
    }

    @Test
    void rejectsPathOutsideRoot(@TempDir Path root) {
        LocalPathPolicy policy = new LocalPathPolicy(List.of(root));

        Assertions.assertThrows(SecurityException.class,
                () -> policy.resolve(root.resolveSibling("outside.bin").toString()));
    }

    @Test
    void normalizesTraversal(@TempDir Path root) {
        LocalPathPolicy policy = new LocalPathPolicy(List.of(root));

        Path resolved = policy.resolve(
                root.resolve("sub/../file.bin").toString());

        Assertions.assertEquals(
                root.resolve("file.bin").toAbsolutePath().normalize(),
                resolved);
    }
}
