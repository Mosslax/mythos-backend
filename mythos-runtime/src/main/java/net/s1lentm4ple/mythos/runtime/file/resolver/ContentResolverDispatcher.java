package net.s1lentm4ple.mythos.runtime.file.resolver;

import java.io.InputStream;

import net.s1lentm4ple.mythos.sdk.file.FileRecord;

public interface ContentResolverDispatcher {

    InputStream resolve(FileRecord record);
}
