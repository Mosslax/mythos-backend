package net.s1lentm4ple.mythos.sdk.data;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.jar.JarFile;
import java.util.regex.Pattern;
import java.util.stream.Stream;

final class TypeNameResolver {

    private static final Map<String, String> PRIMITIVES = Map.ofEntries(
            Map.entry("boolean", "boolean"),
            Map.entry("byte", "byte"),
            Map.entry("short", "short"),
            Map.entry("int", "int"),
            Map.entry("long", "long"),
            Map.entry("float", "float"),
            Map.entry("double", "double"),
            Map.entry("char", "char"));

    private static final Map<String, String> JAVA_TYPES = Map.ofEntries(
            Map.entry("String", "java.lang.String"),
            Map.entry("Integer", "java.lang.Integer"),
            Map.entry("Long", "java.lang.Long"),
            Map.entry("Short", "java.lang.Short"),
            Map.entry("Byte", "java.lang.Byte"),
            Map.entry("Boolean", "java.lang.Boolean"),
            Map.entry("Character", "java.lang.Character"),
            Map.entry("Double", "java.lang.Double"),
            Map.entry("Float", "java.lang.Float"),
            Map.entry("Object", "java.lang.Object"),
            Map.entry("Void", "java.lang.Void"),
            Map.entry("Class", "java.lang.Class"),
            Map.entry("Iterable", "java.lang.Iterable"),
            Map.entry("List", "java.util.List"),
            Map.entry("Set", "java.util.Set"),
            Map.entry("Map", "java.util.Map"),
            Map.entry("Collection", "java.util.Collection"),
            Map.entry("Optional", "java.util.Optional"),
            Map.entry("Date", "java.util.Date"),
            Map.entry("BigDecimal", "java.math.BigDecimal"),
            Map.entry("BigInteger", "java.math.BigInteger"));

    private TypeNameResolver() {
    }

    static String resolve(String spec) {
        Objects.requireNonNull(spec, "spec");
        String normalized = spec.replaceAll("\\s+", "");
        if (normalized.isBlank()) {
            throw new IllegalArgumentException("type spec must not be blank");
        }

        Parser parser = new Parser(normalized);
        String resolved = parser.parseType();
        if (!parser.isAtEnd()) {
            throw new IllegalArgumentException(
                    "unexpected trailing characters in type spec: " + spec);
        }
        return resolved;
    }

    private static String resolveName(String name) {
        if (name.indexOf('.') >= 0) {
            return name;
        }

        String primitive = TypeNameResolver.PRIMITIVES.get(name);
        if (primitive != null) {
            return primitive;
        }

        String javaType = TypeNameResolver.JAVA_TYPES.get(name);
        if (javaType != null) {
            return javaType;
        }

        List<String> candidates = SimpleNameIndex.get().get(name);
        if (candidates == null || candidates.isEmpty()) {
            throw new IllegalArgumentException(
                    "unknown simple type name: " + name);
        }
        if (candidates.size() == 1) {
            return candidates.get(0);
        }

        List<String> javaCandidates = candidates.stream()
                .filter(candidate -> candidate.startsWith("java."))
                .toList();
        if (javaCandidates.size() == 1) {
            return javaCandidates.get(0);
        }
        throw new IllegalArgumentException(
                "ambiguous simple type name: " + name + " -> " + candidates);
    }

    private static final class Parser {

        private final String spec;
        private int position;

        private Parser(String spec) {
            this.spec = spec;
        }

        private String parseType() {
            String name = this.parseName();
            if (this.peek() == '<') {
                this.position++;
                List<String> arguments = new ArrayList<>();
                arguments.add(this.parseType());
                while (this.peek() == ',') {
                    this.position++;
                    arguments.add(this.parseType());
                }
                if (this.peek() != '>') {
                    throw new IllegalArgumentException(
                            "missing '>' in type spec: " + this.spec);
                }
                this.position++;
                return TypeNameResolver.resolveName(name)
                        + "<" + String.join(", ", arguments) + ">";
            }
            return TypeNameResolver.resolveName(name);
        }

        private String parseName() {
            int start = this.position;
            while (!this.isAtEnd()
                    && this.spec.charAt(this.position) != '<'
                    && this.spec.charAt(this.position) != '>'
                    && this.spec.charAt(this.position) != ',') {
                this.position++;
            }
            if (start == this.position) {
                throw new IllegalArgumentException(
                        "missing type name in type spec: " + this.spec);
            }
            return this.spec.substring(start, this.position);
        }

        private char peek() {
            return this.isAtEnd() ? '\0' : this.spec.charAt(this.position);
        }

        private boolean isAtEnd() {
            return this.position >= this.spec.length();
        }
    }

    private static final class SimpleNameIndex {

        private static final AtomicReference<Map<String, List<String>>> INDEX =
                new AtomicReference<>();

        private SimpleNameIndex() {
        }

        private static Map<String, List<String>> get() {
            Map<String, List<String>> current = SimpleNameIndex.INDEX.get();
            if (current != null) {
                return current;
            }

            Map<String, List<String>> built = SimpleNameIndex.build();
            built.replaceAll((name, candidates) -> List.copyOf(candidates));
            Map<String, List<String>> immutable = Map.copyOf(built);
            SimpleNameIndex.INDEX.compareAndSet(null, immutable);
            return SimpleNameIndex.INDEX.get();
        }

        private static Map<String, List<String>> build() {
            Map<String, List<String>> index = new HashMap<>();
            String classpath = System.getProperty("java.class.path", "");
            for (String entry : classpath.split(Pattern.quote(File.pathSeparator))) {
                if (entry.isBlank()) {
                    continue;
                }

                File file = new File(entry);
                if (file.isDirectory()) {
                    SimpleNameIndex.scanDirectory(file, index);
                } else if (entry.toLowerCase(Locale.ROOT).endsWith(".jar")) {
                    SimpleNameIndex.scanJar(file, index);
                }
            }
            return index;
        }

        private static void scanDirectory(
                File root,
                Map<String, List<String>> index) {
            Path rootPath = root.toPath();
            try (Stream<Path> paths = Files.walk(rootPath)) {
                paths.filter(path -> path.toString().endsWith(".class"))
                        .forEach(path -> {
                            String relative = rootPath.relativize(path)
                                    .toString()
                                    .replace('\\', '.')
                                    .replace('/', '.');
                            SimpleNameIndex.addClass(relative, index);
                        });
            } catch (IOException ignored) {
                // Ignore unreadable classpath entries.
            }
        }

        private static void scanJar(
                File jarFile,
                Map<String, List<String>> index) {
            try (JarFile jar = new JarFile(jarFile)) {
                jar.stream()
                        .filter(entry -> entry.getName().endsWith(".class"))
                        .forEach(entry -> SimpleNameIndex.addClass(
                                entry.getName().replace('/', '.'),
                                index));
            } catch (IOException ignored) {
                // Ignore unreadable jars.
            }
        }

        private static void addClass(
                String classResourceName,
                Map<String, List<String>> index) {
            String className = classResourceName;
            if (className.endsWith(".class")) {
                className = className.substring(
                        0,
                        className.length() - ".class".length());
            }
            int innerClass = className.indexOf('$');
            if (innerClass >= 0) {
                return;
            }

            int separator = className.lastIndexOf('.');
            String simpleName = separator >= 0
                    ? className.substring(separator + 1)
                    : className;
            index.computeIfAbsent(simpleName, ignored -> new ArrayList<>())
                    .add(className);
        }
    }
}
