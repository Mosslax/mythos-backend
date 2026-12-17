package net.s1lentm4ple.mythos.runtime.config;

import net.s1lentm4ple.mythos.runtime.file.registry.FileRecordRegistry;
import net.s1lentm4ple.mythos.runtime.file.registry.FileRecordRepository;
import net.s1lentm4ple.mythos.runtime.file.registry.InMemoryFileRecordRegistry;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FileRecordConfig {

    @Bean
    public InMemoryFileRecordRegistry fileRecordRegistry() {
        return new InMemoryFileRecordRegistry();
    }

    @Bean
    public FileRecordRepository fileRecordRepository(
            FileRecordRegistry fileRecordRegistry) {
        return new FileRecordRepository(fileRecordRegistry);
    }
}
