package net.s1lentm4ple.mythos.runtime.file.resolver;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;

import net.s1lentm4ple.mythos.sdk.file.FileRecord;
import net.s1lentm4ple.mythos.sdk.file.Refer;

public final class ContentResolverDispatcher {

    private final List<ReferResolver> resolvers;

    public ContentResolverDispatcher(List<ReferResolver> resolvers) {
        this.resolvers = List.copyOf(Objects.requireNonNull(resolvers, "resolvers"));
    }

    public ResolvedContent resolve(FileRecord record) {
        Objects.requireNonNull(record, "record");
        for (ReferResolver resolver : this.resolvers) {
            for (Refer refer : record.getRefs()) {
                if (!resolver.supports(refer)) {
                    continue;
                }
                try {
                    InputStream content = resolver.resolve(refer);
                    if (content != null) {
                        return new ResolvedContent(refer, content);
                    }
                } catch (IOException ignored) {
                    // Try the next resolver or refer.
                }
            }
        }
        throw new IllegalStateException(
                "no resolver resolved contentId: " + record.getContentId());
    }
}
