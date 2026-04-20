package com.arkobf.exception;

public class AnalysisException extends ObfuscationException {
    private final String className;

    public AnalysisException(String className, String message) {
        super(message);
        this.className = className;
    }

    public AnalysisException(String className, String message, Throwable cause) {
        super(message, cause);
        this.className = className;
    }

    public String getClassName() {
        return className;
    }

    @Override
    public String getMessage() {
        return String.format("Analysis failed for class '%s': %s", className, super.getMessage());
    }
}
