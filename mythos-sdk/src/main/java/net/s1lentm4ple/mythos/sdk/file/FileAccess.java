package net.s1lentm4ple.mythos.sdk.file;

import java.io.InputStream;
import java.util.List;

/**
 * Framework access point for resolving a file handle.
 */
public interface FileAccess {

    InputStream getContent(String contentId);

    List<Refer> getRefers(String contentId);
}
