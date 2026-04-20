package com.arkobf.transformer.optimizer;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.List;

public class MethodInliner extends AbstractTransformer {

    public MethodInliner() {
        super("method_inlining", 50);
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (context.getConfig().getMethodInlining() == null || 
            !context.getConfig().getMethodInlining().isEnabled()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        for (MethodNode method : classNode.methods) {
            inlineMethodCalls(classNode, method, context);
        }
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) && 
               context.getConfig().getMethodInlining() != null &&
               context.getConfig().getMethodInlining().isEnabled();
    }

    private void inlineMethodCalls(ClassNode classNode, MethodNode method, ObfuscationContext context) {
        int maxSize = context.getConfig().getMethodInlining().getMaxSize();

        for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn.getType() == AbstractInsnNode.METHOD_INSN) {
                MethodInsnNode methodCall = (MethodInsnNode) insn;

                // Only inline methods from the same class
                if (!methodCall.owner.equals(classNode.name)) {
                    continue;
                }

                // Find the method to inline
                MethodNode targetMethod = findMethod(classNode.methods, methodCall.name, methodCall.desc);
                if (targetMethod == null) {
                    continue;
                }

                // Check if method is small enough to inline
                if (targetMethod.instructions.size() > maxSize) {
                    continue;
                }

                // Inline the method
                inlineMethod(method, methodCall, targetMethod, context);
            }
        }
    }

    private MethodNode findMethod(List<MethodNode> methods, String name, String desc) {
        for (MethodNode method : methods) {
            if (method.name.equals(name) && method.desc.equals(desc)) {
                return method;
            }
        }
        return null;
    }

    private void inlineMethod(MethodNode caller, MethodInsnNode call, MethodNode callee, ObfuscationContext context) {
        // Simple inlining: just insert the callee's instructions
        // In a real implementation, we'd need to handle:
        // - Parameter passing
        // - Return values
        // - Exception handling
        // - Local variable mapping
        // - Stack frame management

        // For now, skip inlining if method has parameters or return value
        if (!callee.desc.equals("()V")) {
            return;
        }

        // Clone the callee's instructions and insert them
        InsnList inlined = new InsnList();
        for (AbstractInsnNode insn = callee.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            inlined.add(insn.clone(null));
        }

        // Remove the method call
        caller.instructions.insertBefore(call, inlined);
        caller.instructions.remove(call);

        logger.debug("Inlined method {} into method {}", callee.name, caller.name);
    }
}
