package com.arkobf.transformer;

import com.arkobf.core.ObfuscationContext;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class AbstractTransformer implements Transformer {
    protected final Logger logger = LoggerFactory.getLogger(getClass());

    protected final String name;
    protected final int priority;

    protected AbstractTransformer(String name, int priority) {
        this.name = name;
        this.priority = priority;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getPriority() {
        return priority;
    }

    @Override
    public abstract void transform(ClassNode classNode, ObfuscationContext context);

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return context.getConfig().getEnabledTransformers().contains(name);
    }

    protected boolean shouldSkipClass(ClassNode classNode, ObfuscationContext context) {
        String className = classNode.name.replace('/', '.');
        return context.isClassExcluded(className);
    }
}
