package com.arkobf.transformer.flow;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.tree.ClassNode;

public class CallGraphObfuscator extends AbstractTransformer {

    public CallGraphObfuscator() {
        super("call_graph_obfuscation", 221);
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (context.getConfig().getFlowAnalysis() == null ||
            !context.getConfig().getFlowAnalysis().isCallGraphObfuscation()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        logger.debug("Call graph obfuscation enabled for class: {}", classNode.name);
        // Call graph obfuscation would require inter-procedural analysis
        // This is a placeholder for future implementation
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) &&
               context.getConfig().getFlowAnalysis() != null &&
               context.getConfig().getFlowAnalysis().isCallGraphObfuscation();
    }
}
