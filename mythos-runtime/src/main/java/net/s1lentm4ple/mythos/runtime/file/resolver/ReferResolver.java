package net.s1lentm4ple.mythos.runtime.file.resolver;

import java.io.IOException;
import java.io.InputStream;

import net.s1lentm4ple.mythos.sdk.file.Refer;

public interface ReferResolver {

    boolean supports(Refer refer);

    InputStream resolve(Refer refer) throws IOException;
}
