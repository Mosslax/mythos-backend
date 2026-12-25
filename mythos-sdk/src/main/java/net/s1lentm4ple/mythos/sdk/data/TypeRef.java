package net.s1lentm4ple.mythos.sdk.data;

import java.io.Serial;
import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.Objects;

/**
 * Immutable runtime type token for concrete classes and parameterized types.
 *
 * <p>Use {@link #of(Class)} for simple types, or an anonymous subclass such
 * as {@code new TypeRef<List<String>>() {}} for parameterized types.</p>
 *
 * @param <T> value type
 */
public abstract class TypeRef<T> implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String typeName;

    protected TypeRef() {
        this.typeName = TypeRef.captureTypeName(this.getClass());
    }

    private TypeRef(String typeName) {
        this.typeName = Objects.requireNonNull(typeName, "typeName");
    }

    public static <T> TypeRef<T> of(Class<T> type) {
        return new ClassTypeRef<>(Objects.requireNonNull(type, "type").getName());
    }

    public static <T> TypeRef<T> fromString(String spec) {
        return TypeRef.forTypeName(TypeNameResolver.resolve(spec));
    }

    public final String typeName() {
        return this.typeName;
    }

    @Override
    public final boolean equals(Object obj) {
        return obj instanceof TypeRef<?> other
                && this.typeName.equals(other.typeName);
    }

    @Override
    public final int hashCode() {
        return this.typeName.hashCode();
    }

    @Override
    public final String toString() {
        return this.typeName;
    }

    private static <T> TypeRef<T> forTypeName(String typeName) {
        return new SerializedTypeRef<>(typeName);
    }

    private static String captureTypeName(Class<?> owner) {
        Type genericSuperclass = owner.getGenericSuperclass();
        if (!(genericSuperclass instanceof ParameterizedType parameterized)) {
            throw new IllegalStateException(
                    "TypeRef must be created as an anonymous subclass");
        }

        Type[] arguments = parameterized.getActualTypeArguments();
        if (arguments.length != 1 || arguments[0] instanceof TypeVariable<?>) {
            throw new IllegalArgumentException(
                    "TypeRef requires a concrete type argument");
        }
        return arguments[0].getTypeName();
    }

    protected final Object writeReplace() {
        return new SerializedForm(this.typeName);
    }

    private static final class ClassTypeRef<T> extends TypeRef<T> {
        private static final long serialVersionUID = 1L;

        private ClassTypeRef(String typeName) {
            super(typeName);
        }
    }

    private static final class SerializedTypeRef<T> extends TypeRef<T> {
        private static final long serialVersionUID = 1L;

        private SerializedTypeRef(String typeName) {
            super(typeName);
        }
    }

    private static final class SerializedForm implements Serializable {
        private static final long serialVersionUID = 1L;

        private final String typeName;

        private SerializedForm(String typeName) {
            this.typeName = typeName;
        }

        private Object readResolve() {
            return new SerializedTypeRef<>(this.typeName);
        }
    }
}
