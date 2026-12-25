package net.s1lentm4ple.mythos.sdk.file;

import java.io.InputStream;
import java.util.Set;

/**
 * Framework access point for resolving a file handle.
 */
public interface FileAccess {

    InputStream getContent(FileHandle handle);

    Set<Refer> getRefers(String contentId);
}
