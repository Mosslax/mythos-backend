package net.s1lentm4ple.mythos.runtime.config;

import net.s1lentm4ple.mythos.runtime.file.RuntimeFileAccess;
import net.s1lentm4ple.mythos.runtime.file.registry.FileRecordRegistry;
import net.s1lentm4ple.mythos.runtime.file.resolver.ContentResolverDispatcher;
import net.s1lentm4ple.mythos.sdk.file.FileAccessHolder;

import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FileAccessConfig implements InitializingBean, DisposableBean {

    private final RuntimeFileAccess runtimeFileAccess;

    public FileAccessConfig(
            FileRecordRegistry recordRegistry,
            ContentResolverDispatcher resolverDispatcher) {
        this.runtimeFileAccess = new RuntimeFileAccess(recordRegistry, resolverDispatcher);
    }

    @Bean
    public RuntimeFileAccess runtimeFileAccess() {
        return this.runtimeFileAccess;
    }

    @Override
    public void afterPropertiesSet() {
        FileAccessHolder.set(this.runtimeFileAccess);
    }

    @Override
    public void destroy() {
        FileAccessHolder.clear();
    }
}
