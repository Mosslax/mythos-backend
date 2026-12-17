package net.s1lentm4ple.mythos.runtime.file.registry;

import net.s1lentm4ple.mythos.sdk.file.FileRecord;

public interface FileRecordRegistry {

    FileRecord get(String contentId);

    void put(FileRecord record);

    boolean putIfAbsent(FileRecord record);

    FileRecord remove(String contentId);
}
