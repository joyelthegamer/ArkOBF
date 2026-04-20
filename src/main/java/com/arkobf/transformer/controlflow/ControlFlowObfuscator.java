package com.arkobf.transformer.controlflow;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ControlFlowObfuscator extends AbstractTransformer {
    private static final Logger logger = LoggerFactory.getLogger(ControlFlowObfuscator.class);

    public ControlFlowObfuscator() {
        super("control_flow_obfuscation", 200);
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (!context.getConfig().getControlFlowObfuscation().isEnabled()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        logger.debug("Applying control flow obfuscation to class: {}", classNode.name);
        // Individual control flow transformers are applied separately
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) && 
               context.getConfig().getControlFlowObfuscation() != null &&
               context.getConfig().getControlFlowObfuscation().isEnabled();
    }
}
