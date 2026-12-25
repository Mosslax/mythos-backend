package net.s1lentm4ple.mythos.runtime.file.writer;

import java.io.IOException;
import java.io.InputStream;

import net.s1lentm4ple.mythos.sdk.file.Refer;

public interface ReferWriter {

    boolean supports(WriteRequest request);

    Refer write(WriteRequest request, InputStream content) throws IOException;
}
