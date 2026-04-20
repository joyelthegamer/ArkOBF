package com.arkobf.transformer.resource;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.tree.ClassNode;

public class ResourceObfuscator extends AbstractTransformer {

    public ResourceObfuscator() {
        super("resource_obfuscation", 190);
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (context.getConfig().getResourceObfuscation() == null ||
            !context.getConfig().getResourceObfuscation().isEnabled()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        logger.debug("Resource obfuscation enabled for class: {}", classNode.name);
        // Actual resource obfuscation is handled during JAR processing
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) &&
               context.getConfig().getResourceObfuscation() != null &&
               context.getConfig().getResourceObfuscation().isEnabled();
    }
}
