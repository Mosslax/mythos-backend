package net.s1lentm4ple.mythos.runtime.config;

import net.s1lentm4ple.mythos.runtime.file.MemoryContentStore;
import net.s1lentm4ple.mythos.runtime.file.resolver.*;
import net.s1lentm4ple.mythos.runtime.file.writer.*;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

class FileIoConfigTest {

    @Test
    void exposesFileIoBeans() {
        try (AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(
                        FileIoConfig.class,
                        FileRecordConfig.class)) {
            Assertions.assertNotNull(context.getBean(LocalFileResolver.class));

            MemoryContentStore memoryContentStore =
                    context.getBean(MemoryContentStore.class);
            Assertions.assertNotNull(
                    memoryContentStore.store("memory:one", new byte[]{1}));

            Assertions.assertNotNull(
                    context.getBean(ContentResolverDispatcher.class));
            Assertions.assertNotNull(context.getBean(LocalFileWriter.class));
            Assertions.assertNotNull(context.getBean(MemoryWriter.class));
            Assertions.assertNotNull(context.getBean(FileMaterializer.class));
        }
    }
}
