package com.arkobf.core;

import com.arkobf.config.ObfuscationConfig;
import com.arkobf.transformer.Transformer;
import org.objectweb.asm.tree.ClassNode;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class ObfuscationContext {
    private final ObfuscationConfig config;
    private final Map<String, String> classNameMap;
    private final Map<String, String> methodNameMap;
    private final Map<String, String> fieldNameMap;
    private final Set<String> processedClasses;
    private final Statistics statistics;
    private boolean verbose;
    private boolean dryRun;

    public ObfuscationContext(ObfuscationConfig config) {
        this.config = config;
        this.classNameMap = new HashMap<>();
        this.methodNameMap = new HashMap<>();
        this.fieldNameMap = new HashMap<>();
        this.processedClasses = new HashSet<>();
        this.statistics = new Statistics();
        this.verbose = false;
        this.dryRun = false;
    }

    public ObfuscationConfig getConfig() {
        return config;
    }

    public Map<String, String> getClassNameMap() {
        return classNameMap;
    }

    public Map<String, String> getMethodNameMap() {
        return methodNameMap;
    }

    public Map<String, String> getFieldNameMap() {
        return fieldNameMap;
    }

    public Set<String> getProcessedClasses() {
        return processedClasses;
    }

    public Statistics getStatistics() {
        return statistics;
    }

    public boolean isVerbose() {
        return verbose;
    }

    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
    }

    public boolean isDryRun() {
        return dryRun;
    }

    public void setDryRun(boolean dryRun) {
        this.dryRun = dryRun;
    }

    public boolean isClassExcluded(String className) {
        if (config.getExclusions() == null || config.getExclusions().getClasses() == null) {
            return false;
        }
        
        for (String pattern : config.getExclusions().getClasses()) {
            if (matchesPattern(className, pattern)) {
                return true;
            }
        }
        return false;
    }

    public boolean isMethodExcluded(String methodName) {
        if (config.getExclusions() == null || config.getExclusions().getMethods() == null) {
            return false;
        }
        
        for (String pattern : config.getExclusions().getMethods()) {
            if (methodName.equals(pattern)) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesPattern(String text, String pattern) {
        if (pattern.contains("*")) {
            String regex = pattern.replace(".", "\\.").replace("*", ".*");
            return text.matches(regex);
        }
        return text.equals(pattern);
    }

    public static class Statistics {
        private final AtomicInteger classesProcessed;
        private final AtomicInteger methodsObfuscated;
        private final AtomicInteger fieldsObfuscated;
        private final AtomicInteger stringsEncrypted;
        private final AtomicInteger controlFlowsModified;

        public Statistics() {
            this.classesProcessed = new AtomicInteger(0);
            this.methodsObfuscated = new AtomicInteger(0);
            this.fieldsObfuscated = new AtomicInteger(0);
            this.stringsEncrypted = new AtomicInteger(0);
            this.controlFlowsModified = new AtomicInteger(0);
        }

        public void incrementClassesProcessed() {
            classesProcessed.incrementAndGet();
        }

        public void addMethodsObfuscated(int count) {
            methodsObfuscated.addAndGet(count);
        }

        public void addFieldsObfuscated(int count) {
            fieldsObfuscated.addAndGet(count);
        }

        public void addStringsEncrypted(int count) {
            stringsEncrypted.addAndGet(count);
        }

        public void addControlFlowsModified(int count) {
            controlFlowsModified.addAndGet(count);
        }

        public int getClassesProcessed() {
            return classesProcessed.get();
        }

        public int getMethodsObfuscated() {
            return methodsObfuscated.get();
        }

        public int getFieldsObfuscated() {
            return fieldsObfuscated.get();
        }

        public int getStringsEncrypted() {
            return stringsEncrypted.get();
        }

        public int getControlFlowsModified() {
            return controlFlowsModified.get();
        }
    }
}
