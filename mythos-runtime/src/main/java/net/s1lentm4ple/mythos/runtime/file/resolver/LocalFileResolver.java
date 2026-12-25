package net.s1lentm4ple.mythos.runtime.file.resolver;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Objects;

import net.s1lentm4ple.mythos.runtime.file.security.LocalPathPolicy;
import net.s1lentm4ple.mythos.sdk.file.Refer;
import net.s1lentm4ple.mythos.sdk.file.ReferType;

public final class LocalFileResolver implements ReferResolver {

    private final LocalPathPolicy pathPolicy;

    public LocalFileResolver(LocalPathPolicy pathPolicy) {
        this.pathPolicy = Objects.requireNonNull(pathPolicy, "pathPolicy");
    }

    @Override
    public boolean supports(Refer refer) {
        return Objects.requireNonNull(refer, "refer").getType() == ReferType.LOCAL_FILE;
    }

    @Override
    public InputStream resolve(Refer refer) throws IOException {
        Objects.requireNonNull(refer, "refer");
        if (!this.supports(refer)) {
            throw new IllegalArgumentException(
                    "unsupported refer type: " + refer.getType());
        }
        return Files.newInputStream(this.pathPolicy.resolve(refer.getUrl()));
    }
}
