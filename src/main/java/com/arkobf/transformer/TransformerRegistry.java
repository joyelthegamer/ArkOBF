package com.arkobf.transformer;

import com.arkobf.transformer.code.*;
import com.arkobf.transformer.controlflow.*;
import com.arkobf.transformer.flow.*;
import com.arkobf.transformer.name.*;
import com.arkobf.transformer.other.*;
import com.arkobf.transformer.optimizer.*;
import com.arkobf.transformer.resource.*;
import com.arkobf.transformer.string.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class TransformerRegistry {
    private static final Logger logger = LoggerFactory.getLogger(TransformerRegistry.class);

    private final Map<String, Transformer> transformers;

    public TransformerRegistry() {
        this.transformers = new HashMap<>();
    }

    public void initialize() {
        registerTransformers();
        logger.info("Initialized {} transformers", transformers.size());
    }

    private void registerTransformers() {
        // Name obfuscation transformers
        register(new ClassNameObfuscator());
        register(new MethodNameObfuscator());
        register(new FieldNameObfuscator());

        // Control flow transformers
        register(new OpaquePredicateInserter());
        register(new MethodSplitter());
        register(new JumpInserter());
        register(new SwitchObfuscator());
        register(new LoopObfuscator());

        // String encryption transformers
        register(new XorStringEncryption());
        register(new AesStringEncryption());

        // Optimizer transformers
        register(new MethodInliner());
        register(new ConstantFolder());
        register(new DeadCodeRemover());

        // Code transformation transformers
        register(new CodeSplitter());
        register(new DeadCodeInserter());
        register(new OpaqueConstantInserter());
        register(new NumberObfuscator());

        // Resource transformers
        register(new ResourceRenamer());

        // Flow analysis transformers
        register(new FlowFlattener());
        register(new CallGraphObfuscator());

        // Other transformers
        register(new LocalVariableObfuscator());
        register(new ExceptionObfuscator());
        register(new AnnotationRemover());
    }

    public void register(Transformer transformer) {
        transformers.put(transformer.getName(), transformer);
        logger.debug("Registered transformer: {}", transformer.getName());
    }

    public Transformer getTransformer(String name) {
        return transformers.get(name);
    }

    public Map<String, Transformer> getAllTransformers() {
        return new HashMap<>(transformers);
    }
}
