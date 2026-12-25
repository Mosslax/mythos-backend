package net.s1lentm4ple.mythos.runtime.config;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import net.s1lentm4ple.mythos.runtime.file.MemoryContentStore;
import net.s1lentm4ple.mythos.runtime.file.FileRecordRegistry;
import net.s1lentm4ple.mythos.runtime.file.resolver.*;
import net.s1lentm4ple.mythos.runtime.file.security.LocalPathPolicy;
import net.s1lentm4ple.mythos.runtime.file.writer.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FileIoConfig {

    @Bean
    public LocalPathPolicy localPathPolicy(
            @Value("${mythos.runtime.file.local.roots:.}")
            String roots) {
        List<Path> allowedRoots = new ArrayList<>();
        for (String root : roots.split(",")) {
            if (!root.isBlank()) {
                allowedRoots.add(Path.of(root.trim()));
            }
        }
        return new LocalPathPolicy(allowedRoots);
    }

    @Bean
    public LocalFileResolver localFileResolver(LocalPathPolicy localPathPolicy) {
        return new LocalFileResolver(localPathPolicy);
    }

    @Bean
    public MemoryContentStore memoryContentStore(
            @Value("${mythos.runtime.file.memory.max-entry-bytes:10485760}")
            long maxEntryBytes,
            @Value("${mythos.runtime.file.memory.max-total-bytes:1073741824}")
            long maxTotalBytes) {
        return new MemoryContentStore(maxEntryBytes, maxTotalBytes);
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
    public LocalFileWriter localFileWriter(LocalPathPolicy localPathPolicy) {
        return new LocalFileWriter(localPathPolicy);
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
