package net.s1lentm4ple.mythos.sdk.file;

/**
 * Resolution strategy for a {@link Refer}.
 *
 * <p>Values identify how a location is interpreted. They intentionally do
 * not carry transport or availability policy such as cross-node portability;
 * the runtime resolver registry decides which types are usable in a given
 * process or node.</p>
 */
public enum ReferType {
    /** Local filesystem path. */
    LOCAL_FILE,

    /** Network URL; the scheme is carried by the location, not by this type. */
    URL,

    /** Object-storage object, such as S3, OSS, or MinIO. */
    OBJECT_STORAGE,

    /** In-process buffer. */
    MEMORY
}
