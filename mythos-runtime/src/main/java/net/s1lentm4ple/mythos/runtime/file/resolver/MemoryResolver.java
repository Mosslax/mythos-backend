package net.s1lentm4ple.mythos.runtime.file.resolver;

import java.io.InputStream;
import java.util.Objects;

import net.s1lentm4ple.mythos.runtime.file.MemoryContentStore;
import net.s1lentm4ple.mythos.sdk.file.Refer;
import net.s1lentm4ple.mythos.sdk.file.ReferType;

public final class MemoryResolver implements ReferResolver {

    private final MemoryContentStore store;

    public MemoryResolver(MemoryContentStore store) {
        this.store = Objects.requireNonNull(store, "store");
    }

    @Override
    public boolean supports(Refer refer) {
        return Objects.requireNonNull(refer, "refer").getType() == ReferType.MEMORY;
    }

    @Override
    public InputStream resolve(Refer refer) {
        Objects.requireNonNull(refer, "refer");
        if (!this.supports(refer)) {
            throw new IllegalArgumentException(
                    "unsupported refer type: " + refer.getType());
        }
        return this.store.openStream(refer.getUrl());
    }
}
