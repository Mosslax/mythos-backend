package net.s1lentm4ple.mythos.runtime.file.security;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public final class LocalPathPolicy {

    private final List<Path> allowedRoots;

    public LocalPathPolicy(List<Path> allowedRoots) {
        this.allowedRoots = List.copyOf(
                Objects.requireNonNull(allowedRoots, "allowedRoots"))
                .stream()
                .map(path -> path.toAbsolutePath().normalize())
                .toList();
    }

    public Path resolve(String target) {
        Path path = Path.of(Objects.requireNonNull(target, "target"))
                .toAbsolutePath()
                .normalize();

        boolean allowed = this.allowedRoots.stream()
                .anyMatch(path::startsWith);
        if (!allowed) {
            throw new SecurityException(
                    "path outside allowed roots: " + path);
        }
        return path;
    }
}
