package net.s1lentm4ple.mythos.runtime.file.writer;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

import net.s1lentm4ple.mythos.runtime.file.MemoryContentStore;
import net.s1lentm4ple.mythos.sdk.file.Refer;
import net.s1lentm4ple.mythos.sdk.file.ReferType;

public final class MemoryWriter implements ReferWriter {

    private final MemoryContentStore store;

    public MemoryWriter(MemoryContentStore store) {
        this.store = Objects.requireNonNull(store, "store");
    }

    @Override
    public boolean supports(WriteRequest request) {
        return Objects.requireNonNull(request, "request").type() == ReferType.MEMORY;
    }

    @Override
    public Refer write(WriteRequest request, InputStream content) throws IOException {
        Objects.requireNonNull(request, "request");
        Objects.requireNonNull(content, "content");
        if (!this.supports(request)) {
            throw new IllegalArgumentException(
                    "unsupported write type: " + request.type());
        }
        return this.store.store(
                request.url(),
                content,
                request.policy() == WritePolicy.REPLACE);
    }
}
