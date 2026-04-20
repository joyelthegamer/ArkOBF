package com.arkobf.config;

public class TransformerConfig {
    private String name;
    private boolean enabled;
    private int priority;
    private java.util.Map<String, Object> parameters;

    public TransformerConfig() {
        this.enabled = true;
        this.priority = 100;
        this.parameters = new java.util.HashMap<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public java.util.Map<String, Object> getParameters() {
        return parameters;
    }

    public void setParameters(java.util.Map<String, Object> parameters) {
        this.parameters = parameters;
    }

    public <T> T getParameter(String key, Class<T> type, T defaultValue) {
        Object value = parameters.get(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return type.cast(value);
        } catch (ClassCastException e) {
            return defaultValue;
        }
    }
}
