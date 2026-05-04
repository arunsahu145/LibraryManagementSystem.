package org.slf4j;

/**
 * Minimal SLF4J-compatible logger used to satisfy the bundled SQLite driver.
 */
public interface Logger {

    default boolean isTraceEnabled() {
        return false;
    }

    default void trace(String message) {
    }

    default void trace(String message, Object arg) {
    }

    default void trace(String message, Object arg1, Object arg2) {
    }

    default void debug(String message) {
    }

    default void info(String message) {
    }

    default void warn(String message) {
    }

    default void error(String message) {
        System.err.println(message);
    }

    default void error(String message, Throwable throwable) {
        System.err.println(message);
        if (throwable != null) {
            throwable.printStackTrace(System.err);
        }
    }
}
