package net.s1lentm4ple.mythos.runtime.config;

import net.s1lentm4ple.mythos.runtime.file.RuntimeFileAccess;
import net.s1lentm4ple.mythos.runtime.file.registry.FileRecordRegistry;
import net.s1lentm4ple.mythos.sdk.file.FileRecord;
import net.s1lentm4ple.mythos.sdk.file.FileAccessHolder;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class FileAccessConfigTest {

    @AfterEach
    void clearAccess() {
        FileAccessHolder.clear();
    }

    @Test
    void registersAndClearsAccess() {
        FileRecordRegistry registry = new FileRecordRegistry() {
            @Override
            public FileRecord get(String contentId) {
                return null;
            }

            @Override
            public void put(FileRecord record) {
            }

            @Override
            public boolean putIfAbsent(FileRecord record) {
                return false;
            }

            @Override
            public FileRecord remove(String contentId) {
                return null;
            }
        };
        FileAccessConfig config = new FileAccessConfig(
                registry,
                record -> null);

        config.afterPropertiesSet();

        Assertions.assertNotNull(FileAccessHolder.get());
        Assertions.assertInstanceOf(RuntimeFileAccess.class, FileAccessHolder.get());

        config.destroy();

        Assertions.assertThrows(IllegalStateException.class, FileAccessHolder::get);
    }
}
