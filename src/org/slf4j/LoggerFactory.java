package org.slf4j;

/**
 * Minimal SLF4J-compatible factory that returns a shared no-op logger.
 */
public final class LoggerFactory {

    private static final Logger NO_OP_LOGGER = new Logger() {
    };

    private LoggerFactory() {
    }

    public static Logger getLogger(Class<?> clazz) {
        return NO_OP_LOGGER;
    }
}
