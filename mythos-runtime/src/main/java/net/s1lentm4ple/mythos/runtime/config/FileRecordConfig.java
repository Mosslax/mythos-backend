package net.s1lentm4ple.mythos.runtime.config;

import net.s1lentm4ple.mythos.runtime.file.registry.FileRecordRegistry;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FileRecordConfig {

    @Bean
    public FileRecordRegistry fileRecordRegistry() {
        return new FileRecordRegistry();
    }
}
