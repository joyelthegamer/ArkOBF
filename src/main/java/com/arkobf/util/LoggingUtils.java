package com.arkobf.util;

import org.slf4j.Logger;

public class LoggingUtils {

    public static void logMethodEntry(Logger logger, String methodName) {
        if (logger.isDebugEnabled()) {
            logger.debug("Entering method: {}", methodName);
        }
    }

    public static void logMethodExit(Logger logger, String methodName) {
        if (logger.isDebugEnabled()) {
            logger.debug("Exiting method: {}", methodName);
        }
    }

    public static void logClassProcessing(Logger logger, String className, String transformerName) {
        if (logger.isDebugEnabled()) {
            logger.debug("Processing class {} with transformer {}", className, transformerName);
        }
    }

    public static void logStatistics(Logger logger, String className, int methodsObfuscated,
                                       int fieldsObfuscated, int stringsEncrypted) {
        if (logger.isInfoEnabled()) {
            logger.info("Statistics for class {}: {} methods, {} fields, {} strings",
                className, methodsObfuscated, fieldsObfuscated, stringsEncrypted);
        }
    }

    public static void logError(Logger logger, String message, Throwable throwable) {
        logger.error(message, throwable);
    }

    public static void logWarning(Logger logger, String message) {
        logger.warn(message);
    }
}
