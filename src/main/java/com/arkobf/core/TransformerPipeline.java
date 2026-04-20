package com.arkobf.core;

import com.arkobf.config.ObfuscationConfig;
import com.arkobf.transformer.Transformer;
import com.arkobf.transformer.TransformerRegistry;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TransformerPipeline {
    private static final Logger logger = LoggerFactory.getLogger(TransformerPipeline.class);

    private final ObfuscationContext context;
    private final TransformerRegistry registry;
    private final List<Transformer> transformers;

    public TransformerPipeline(ObfuscationContext context, TransformerRegistry registry) {
        this.context = context;
        this.registry = registry;
        this.transformers = new ArrayList<>();
    }

    public void configure(ObfuscationConfig config) {
        transformers.clear();

        for (String transformerName : config.getEnabledTransformers()) {
            Transformer transformer = registry.getTransformer(transformerName);
            if (transformer != null) {
                transformers.add(transformer);
                logger.debug("Added transformer: {}", transformerName);
            } else {
                logger.warn("Transformer not found: {}", transformerName);
            }
        }

        // Sort transformers by priority
        transformers.sort(Comparator.comparingInt(Transformer::getPriority));

        logger.info("Configured pipeline with {} transformers", transformers.size());
    }

    public void transform(ClassNode classNode) {
        for (Transformer transformer : transformers) {
            try {
                if (transformer.isEnabled(context)) {
                    logger.debug("Applying transformer: {} to class: {}", 
                            transformer.getName(), classNode.name);
                    
                    long startTime = System.currentTimeMillis();
                    transformer.transform(classNode, context);
                    long duration = System.currentTimeMillis() - startTime;
                    
                    logger.debug("Transformer {} completed in {}ms", transformer.getName(), duration);
                }
            } catch (Exception e) {
                logger.error("Error applying transformer {} to class {}: {}", 
                        transformer.getName(), classNode.name, e.getMessage(), e);
                throw e;
            }
        }
    }

    public List<Transformer> getTransformers() {
        return new ArrayList<>(transformers);
    }
}
