package net.s1lentm4ple.mythos.runtime.config;

import java.util.List;

import net.s1lentm4ple.mythos.runtime.file.resolver.ContentResolverDispatcher;
import net.s1lentm4ple.mythos.runtime.file.resolver.LocalFileResolver;
import net.s1lentm4ple.mythos.runtime.file.resolver.MemoryResolver;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ResolverConfig {

    @Bean
    public LocalFileResolver localFileResolver() {
        return new LocalFileResolver();
    }

    @Bean
    public MemoryResolver memoryResolver(
            @Value("${mythos.runtime.file.memory.max-entry-bytes:10485760}")
            long maxEntryBytes) {
        return new MemoryResolver(maxEntryBytes);
    }

    @Bean
    public ContentResolverDispatcher contentResolverDispatcher(
            LocalFileResolver localFileResolver,
            MemoryResolver memoryResolver) {
        return new ContentResolverDispatcher(
                List.of(localFileResolver, memoryResolver));
    }
}
