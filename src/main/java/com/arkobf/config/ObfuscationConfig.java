package com.arkobf.config;

import java.util.*;

public class ObfuscationConfig {
    private List<String> enabledTransformers;
    private NameObfuscationConfig nameObfuscation;
    private StringEncryptionConfig stringEncryption;
    private ControlFlowObfuscationConfig controlFlowObfuscation;
    private MethodInliningConfig methodInlining;
    private CodeTransformationConfig codeTransformation;
    private ResourceObfuscationConfig resourceObfuscation;
    private FlowAnalysisConfig flowAnalysis;
    private ExclusionConfig exclusions;

    public static ObfuscationConfig createDefault() {
        ObfuscationConfig config = new ObfuscationConfig();
        config.setEnabledTransformers(Arrays.asList(
            "name_obfuscation",
            "string_encryption",
            "control_flow_obfuscation"
        ));
        
        NameObfuscationConfig nameConfig = new NameObfuscationConfig();
        nameConfig.setEnabled(true);
        nameConfig.setClasses(true);
        nameConfig.setMethods(true);
        nameConfig.setFields(true);
        nameConfig.setPackages(false);
        nameConfig.setPreserveSerial(true);
        nameConfig.setPreserveMain(true);
        nameConfig.setPreserveAnnotations(new ArrayList<>());
        config.setNameObfuscation(nameConfig);
        
        StringEncryptionConfig stringConfig = new StringEncryptionConfig();
        stringConfig.setEnabled(true);
        stringConfig.setAlgorithm("xor");
        stringConfig.setKey("default_key");
        stringConfig.setMinLength(5);
        config.setStringEncryption(stringConfig);
        
        ControlFlowObfuscationConfig flowConfig = new ControlFlowObfuscationConfig();
        flowConfig.setEnabled(true);
        flowConfig.setOpaquePredicates(true);
        flowConfig.setMethodSplitting(true);
        flowConfig.setJumpInsertion(true);
        flowConfig.setSwitchObfuscation(false);
        flowConfig.setLoopObfuscation(true);
        config.setControlFlowObfuscation(flowConfig);
        
        ExclusionConfig exclusionConfig = new ExclusionConfig();
        exclusionConfig.setClasses(new ArrayList<>());
        exclusionConfig.setMethods(Arrays.asList("toString", "equals", "hashCode"));
        config.setExclusions(exclusionConfig);
        
        return config;
    }

    // Getters and Setters
    public List<String> getEnabledTransformers() {
        return enabledTransformers;
    }

    public void setEnabledTransformers(List<String> enabledTransformers) {
        this.enabledTransformers = enabledTransformers;
    }

    public NameObfuscationConfig getNameObfuscation() {
        return nameObfuscation;
    }

    public void setNameObfuscation(NameObfuscationConfig nameObfuscation) {
        this.nameObfuscation = nameObfuscation;
    }

    public StringEncryptionConfig getStringEncryption() {
        return stringEncryption;
    }

    public void setStringEncryption(StringEncryptionConfig stringEncryption) {
        this.stringEncryption = stringEncryption;
    }

    public ControlFlowObfuscationConfig getControlFlowObfuscation() {
        return controlFlowObfuscation;
    }

    public void setControlFlowObfuscation(ControlFlowObfuscationConfig controlFlowObfuscation) {
        this.controlFlowObfuscation = controlFlowObfuscation;
    }

    public MethodInliningConfig getMethodInlining() {
        return methodInlining;
    }

    public void setMethodInlining(MethodInliningConfig methodInlining) {
        this.methodInlining = methodInlining;
    }

    public CodeTransformationConfig getCodeTransformation() {
        return codeTransformation;
    }

    public void setCodeTransformation(CodeTransformationConfig codeTransformation) {
        this.codeTransformation = codeTransformation;
    }

    public ResourceObfuscationConfig getResourceObfuscation() {
        return resourceObfuscation;
    }

    public void setResourceObfuscation(ResourceObfuscationConfig resourceObfuscation) {
        this.resourceObfuscation = resourceObfuscation;
    }

    public FlowAnalysisConfig getFlowAnalysis() {
        return flowAnalysis;
    }

    public void setFlowAnalysis(FlowAnalysisConfig flowAnalysis) {
        this.flowAnalysis = flowAnalysis;
    }

    public ExclusionConfig getExclusions() {
        return exclusions;
    }

    public void setExclusions(ExclusionConfig exclusions) {
        this.exclusions = exclusions;
    }

    // Nested config classes
    public static class NameObfuscationConfig {
        private boolean enabled;
        private boolean classes;
        private boolean methods;
        private boolean fields;
        private boolean packages;
        private boolean preserveSerial;
        private boolean preserveMain;
        private List<String> preserveAnnotations;

        // Getters and Setters
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public boolean isClasses() { return classes; }
        public void setClasses(boolean classes) { this.classes = classes; }
        public boolean isMethods() { return methods; }
        public void setMethods(boolean methods) { this.methods = methods; }
        public boolean isFields() { return fields; }
        public void setFields(boolean fields) { this.fields = fields; }
        public boolean isPackages() { return packages; }
        public void setPackages(boolean packages) { this.packages = packages; }
        public boolean isPreserveSerial() { return preserveSerial; }
        public void setPreserveSerial(boolean preserveSerial) { this.preserveSerial = preserveSerial; }
        public boolean isPreserveMain() { return preserveMain; }
        public void setPreserveMain(boolean preserveMain) { this.preserveMain = preserveMain; }
        public List<String> getPreserveAnnotations() { return preserveAnnotations; }
        public void setPreserveAnnotations(List<String> preserveAnnotations) { this.preserveAnnotations = preserveAnnotations; }
    }

    public static class StringEncryptionConfig {
        private boolean enabled;
        private String algorithm;
        private String key;
        private int minLength;

        // Getters and Setters
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getAlgorithm() { return algorithm; }
        public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }
        public String getKey() { return key; }
        public void setKey(String key) { this.key = key; }
        public int getMinLength() { return minLength; }
        public void setMinLength(int minLength) { this.minLength = minLength; }
    }

    public static class ControlFlowObfuscationConfig {
        private boolean enabled;
        private boolean opaquePredicates;
        private boolean methodSplitting;
        private boolean jumpInsertion;
        private boolean switchObfuscation;
        private boolean loopObfuscation;

        // Getters and Setters
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public boolean isOpaquePredicates() { return opaquePredicates; }
        public void setOpaquePredicates(boolean opaquePredicates) { this.opaquePredicates = opaquePredicates; }
        public boolean isMethodSplitting() { return methodSplitting; }
        public void setMethodSplitting(boolean methodSplitting) { this.methodSplitting = methodSplitting; }
        public boolean isJumpInsertion() { return jumpInsertion; }
        public void setJumpInsertion(boolean jumpInsertion) { this.jumpInsertion = jumpInsertion; }
        public boolean isSwitchObfuscation() { return switchObfuscation; }
        public void setSwitchObfuscation(boolean switchObfuscation) { this.switchObfuscation = switchObfuscation; }
        public boolean isLoopObfuscation() { return loopObfuscation; }
        public void setLoopObfuscation(boolean loopObfuscation) { this.loopObfuscation = loopObfuscation; }
    }

    public static class MethodInliningConfig {
        private boolean enabled;
        private int maxSize;
        private boolean inlineGettersSetters;

        // Getters and Setters
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public int getMaxSize() { return maxSize; }
        public void setMaxSize(int maxSize) { this.maxSize = maxSize; }
        public boolean isInlineGettersSetters() { return inlineGettersSetters; }
        public void setInlineGettersSetters(boolean inlineGettersSetters) { this.inlineGettersSetters = inlineGettersSetters; }
    }

    public static class CodeTransformationConfig {
        private boolean enabled;
        private boolean codeSplitting;
        private boolean deadCodeInsertion;
        private boolean opaqueConstants;
        private boolean numberObfuscation;

        // Getters and Setters
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public boolean isCodeSplitting() { return codeSplitting; }
        public void setCodeSplitting(boolean codeSplitting) { this.codeSplitting = codeSplitting; }
        public boolean isDeadCodeInsertion() { return deadCodeInsertion; }
        public void setDeadCodeInsertion(boolean deadCodeInsertion) { this.deadCodeInsertion = deadCodeInsertion; }
        public boolean isOpaqueConstants() { return opaqueConstants; }
        public void setOpaqueConstants(boolean opaqueConstants) { this.opaqueConstants = opaqueConstants; }
        public boolean isNumberObfuscation() { return numberObfuscation; }
        public void setNumberObfuscation(boolean numberObfuscation) { this.numberObfuscation = numberObfuscation; }
    }

    public static class ResourceObfuscationConfig {
        private boolean enabled;
        private boolean renameFiles;
        private boolean encryptContent;

        // Getters and Setters
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public boolean isRenameFiles() { return renameFiles; }
        public void setRenameFiles(boolean renameFiles) { this.renameFiles = renameFiles; }
        public boolean isEncryptContent() { return encryptContent; }
        public void setEncryptContent(boolean encryptContent) { this.encryptContent = encryptContent; }
    }

    public static class FlowAnalysisConfig {
        private boolean enabled;
        private boolean flowFlattening;
        private boolean callGraphObfuscation;

        // Getters and Setters
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public boolean isFlowFlattening() { return flowFlattening; }
        public void setFlowFlattening(boolean flowFlattening) { this.flowFlattening = flowFlattening; }
        public boolean isCallGraphObfuscation() { return callGraphObfuscation; }
        public void setCallGraphObfuscation(boolean callGraphObfuscation) { this.callGraphObfuscation = callGraphObfuscation; }
    }

    public static class ExclusionConfig {
        private List<String> classes;
        private List<String> methods;

        // Getters and Setters
        public List<String> getClasses() { return classes; }
        public void setClasses(List<String> classes) { this.classes = classes; }
        public List<String> getMethods() { return methods; }
        public void setMethods(List<String> methods) { this.methods = methods; }
    }
}
