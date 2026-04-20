package com.arkobf.exception;

public class TransformerException extends ObfuscationException {
    private final String transformerName;
    private final String className;

    public TransformerException(String transformerName, String className, String message) {
        super(message);
        this.transformerName = transformerName;
        this.className = className;
    }

    public TransformerException(String transformerName, String className, String message, Throwable cause) {
        super(message, cause);
        this.transformerName = transformerName;
        this.className = className;
    }

    public String getTransformerName() {
        return transformerName;
    }

    public String getClassName() {
        return className;
    }

    @Override
    public String getMessage() {
        return String.format("Transformer '%s' failed on class '%s': %s",
            transformerName, className, super.getMessage());
    }
}
