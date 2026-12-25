package net.s1lentm4ple.mythos.runtime.file.writer;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.Objects;

import net.s1lentm4ple.mythos.runtime.file.security.LocalPathPolicy;
import net.s1lentm4ple.mythos.sdk.file.Refer;
import net.s1lentm4ple.mythos.sdk.file.ReferType;

public final class LocalFileWriter implements ReferWriter {

    private final LocalPathPolicy pathPolicy;

    public LocalFileWriter(LocalPathPolicy pathPolicy) {
        this.pathPolicy = Objects.requireNonNull(pathPolicy, "pathPolicy");
    }

    @Override
    public boolean supports(WriteRequest request) {
        return Objects.requireNonNull(request, "request").type() == ReferType.LOCAL_FILE;
    }

    @Override
    public Refer write(WriteRequest request, InputStream content) throws IOException {
        Objects.requireNonNull(request, "request");
        Objects.requireNonNull(content, "content");
        if (!this.supports(request)) {
            throw new IllegalArgumentException(
                    "unsupported write type: " + request.type());
        }

        Path target = this.pathPolicy.resolve(request.url());
        if (request.policy() == WritePolicy.FAIL_IF_EXISTS
                && Files.exists(target)) {
            throw new FileAlreadyExistsException(target.toString());
        }

        Path parent = target.getParent();
        if (parent == null) {
            throw new IllegalArgumentException("target has no parent directory");
        }
        Files.createDirectories(parent);

        Path temp = Files.createTempFile(parent, target.getFileName().toString(), ".tmp");
        boolean moved = false;
        try {
            Files.copy(content, temp, StandardCopyOption.REPLACE_EXISTING);
            try {
                Files.move(temp, target,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
            moved = true;
        } finally {
            if (!moved) {
                Files.deleteIfExists(temp);
            }
        }

        return new Refer(ReferType.LOCAL_FILE, request.url());
    }
}
