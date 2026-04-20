package com.arkobf.transformer.optimizer;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.tree.*;

import java.util.HashSet;
import java.util.Set;

public class UnusedMethodRemover extends AbstractTransformer {

    public UnusedMethodRemover() {
        super("unused_method_removal", 55);
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (shouldSkipClass(classNode, context)) {
            return;
        }

        Set<String> usedMethods = findUsedMethods(classNode);
        removeUnusedMethods(classNode, usedMethods);
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context);
    }

    private Set<String> findUsedMethods(ClassNode classNode) {
        Set<String> usedMethods = new HashSet<>();

        for (MethodNode method : classNode.methods) {
            // Skip main method
            if (method.name.equals("main") && method.desc.equals("([Ljava/lang/String;)V")) {
                usedMethods.add(method.name + method.desc);
                continue;
            }

            // Skip constructors
            if (method.name.equals("<init>") || method.name.equals("<clinit>")) {
                usedMethods.add(method.name + method.desc);
                continue;
            }

            // Skip methods with specific access flags
            if ((method.access & org.objectweb.asm.Opcodes.ACC_PUBLIC) != 0) {
                usedMethods.add(method.name + method.desc);
                continue;
            }
        }

        // Scan all method calls
        for (MethodNode method : classNode.methods) {
            for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
                if (insn.getType() == AbstractInsnNode.METHOD_INSN) {
                    MethodInsnNode methodCall = (MethodInsnNode) insn;
                    // Track calls to methods in the same class
                    if (methodCall.owner.equals(classNode.name)) {
                        usedMethods.add(methodCall.name + methodCall.desc);
                    }
                }
            }
        }

        return usedMethods;
    }

    private void removeUnusedMethods(ClassNode classNode, Set<String> usedMethods) {
        int removed = 0;

        for (int i = classNode.methods.size() - 1; i >= 0; i--) {
            MethodNode method = classNode.methods.get(i);
            String key = method.name + method.desc;

            if (!usedMethods.contains(key) &&
                !method.name.equals("<init>") &&
                !method.name.equals("<clinit>")) {

                classNode.methods.remove(i);
                removed++;
                logger.debug("Removed unused method: {}.{}", classNode.name, method.name);
            }
        }

        if (removed > 0) {
            logger.debug("Removed {} unused methods from class: {}", removed, classNode.name);
        }
    }
}
