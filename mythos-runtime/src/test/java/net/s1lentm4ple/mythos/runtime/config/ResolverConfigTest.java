package net.s1lentm4ple.mythos.runtime.config;

import net.s1lentm4ple.mythos.runtime.file.resolver.*;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

class ResolverConfigTest {

    @Test
    void exposesResolverBeans() {
        try (AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(ResolverConfig.class)) {
            Assertions.assertNotNull(context.getBean(LocalFileResolver.class));

            MemoryResolver memoryResolver = context.getBean(MemoryResolver.class);
            Assertions.assertNotNull(memoryResolver.store("memory:one", new byte[]{1}));

            Assertions.assertNotNull(
                    context.getBean(ContentResolverDispatcher.class));
        }
    }
}
