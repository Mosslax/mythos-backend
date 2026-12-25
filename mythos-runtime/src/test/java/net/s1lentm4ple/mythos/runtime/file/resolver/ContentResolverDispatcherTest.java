package net.s1lentm4ple.mythos.runtime.file.resolver;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Set;

import net.s1lentm4ple.mythos.sdk.file.FileRecord;
import net.s1lentm4ple.mythos.sdk.file.Metadata;
import net.s1lentm4ple.mythos.sdk.file.Refer;
import net.s1lentm4ple.mythos.sdk.file.ReferType;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ContentResolverDispatcherTest {

    @Test
    void resolvesWithFirstSupportedResolver() {
        InputStream expected = new ByteArrayInputStream(new byte[]{1});
        FileRecord record = new FileRecord(
                "provisional:one",
                Set.of(new Refer(ReferType.MEMORY, "memory:one")),
                new Metadata());
        ContentResolverDispatcher dispatcher = new ContentResolverDispatcher(
                List.of(ContentResolverDispatcherTest.returning(expected)));

        Assertions.assertSame(expected, dispatcher.resolve(record).content());
    }

    @Test
    void fallsBackAfterIoFailure() {
        InputStream expected = new ByteArrayInputStream(new byte[]{2});
        ReferResolver failing = new ReferResolver() {
            @Override
            public boolean supports(Refer refer) {
                return true;
            }

            @Override
            public InputStream resolve(Refer refer) throws IOException {
                throw new IOException("failed");
            }
        };
        FileRecord record = new FileRecord(
                "provisional:one",
                Set.of(new Refer(ReferType.MEMORY, "memory:one")),
                new Metadata());
        ContentResolverDispatcher dispatcher = new ContentResolverDispatcher(
                List.of(failing, ContentResolverDispatcherTest.returning(expected)));

        Assertions.assertSame(expected, dispatcher.resolve(record).content());
    }

    @Test
    void rejectsWhenNoResolverSupports() {
        FileRecord record = new FileRecord(
                "provisional:one",
                Set.of(new Refer(ReferType.MEMORY, "memory:one")),
                new Metadata());
        ContentResolverDispatcher dispatcher = new ContentResolverDispatcher(
                List.of(new ReferResolver() {
                    @Override
                    public boolean supports(Refer refer) {
                        return false;
                    }

                    @Override
                    public InputStream resolve(Refer refer) {
                        return null;
                    }
                }));

        Assertions.assertThrows(IllegalStateException.class,
                () -> dispatcher.resolve(record));
    }

    private static ReferResolver returning(InputStream content) {
        return new ReferResolver() {
            @Override
            public boolean supports(Refer refer) {
                return true;
            }

            @Override
            public InputStream resolve(Refer refer) {
                return content;
            }
        };
    }
}
