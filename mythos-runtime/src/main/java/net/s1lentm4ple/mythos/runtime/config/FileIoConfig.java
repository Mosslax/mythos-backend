package net.s1lentm4ple.mythos.runtime.config;

import java.util.List;

import net.s1lentm4ple.mythos.runtime.file.MemoryContentStore;
import net.s1lentm4ple.mythos.runtime.file.registry.FileRecordRegistry;
import net.s1lentm4ple.mythos.runtime.file.resolver.*;
import net.s1lentm4ple.mythos.runtime.file.writer.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FileIoConfig {

    @Bean
    public LocalFileResolver localFileResolver() {
        return new LocalFileResolver();
    }

    @Bean
    public MemoryContentStore memoryContentStore(
            @Value("${mythos.runtime.file.memory.max-entry-bytes:10485760}")
            long maxEntryBytes) {
        return new MemoryContentStore(maxEntryBytes);
    }

    @Bean
    public MemoryResolver memoryResolver(MemoryContentStore memoryContentStore) {
        return new MemoryResolver(memoryContentStore);
    }

    @Bean
    public ContentResolverDispatcher contentResolverDispatcher(
            LocalFileResolver localFileResolver,
            MemoryResolver memoryResolver) {
        return new ContentResolverDispatcher(
                List.of(localFileResolver, memoryResolver));
    }

    @Bean
    public LocalFileWriter localFileWriter() {
        return new LocalFileWriter();
    }

    @Bean
    public MemoryWriter memoryWriter(MemoryContentStore memoryContentStore) {
        return new MemoryWriter(memoryContentStore);
    }

    @Bean
    public FileMaterializer fileMaterializer(
            List<ReferWriter> writers,
            FileRecordRegistry recordRegistry) {
        return new FileMaterializer(writers, recordRegistry);
    }
}
