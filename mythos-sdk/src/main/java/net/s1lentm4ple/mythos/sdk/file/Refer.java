package net.s1lentm4ple.mythos.sdk.file;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode(of = {"type", "url"})
public final class Refer implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final ReferType type;
    private final String url;
    private final ContentAssertion assertion;
    private final Metadata hints;

    public Refer(ReferType type, String url) {
        this(type, url, null, new Metadata());
    }

    public Refer(ReferType type, String url, ContentAssertion assertion) {
        this(type, url, assertion, new Metadata());
    }

    public Refer(ReferType type, String url, ContentAssertion assertion, Metadata hints) {
        this.type = Objects.requireNonNull(type, "type");
        this.url = Objects.requireNonNull(url, "url");
        this.assertion = assertion;
        this.hints = Objects.requireNonNull(hints, "hints");
    }
}
