package com.arkobf.transformer.controlflow;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.Random;

public class MethodSplitter extends AbstractTransformer {
    private final Random random;

    public MethodSplitter() {
        super("method_splitter", 201);
        this.random = new Random();
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (!context.getConfig().getControlFlowObfuscation().isMethodSplitting()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        for (MethodNode method : classNode.methods) {
            if (shouldSplitMethod(method)) {
                splitMethod(classNode, method, context);
                context.getStatistics().addControlFlowsModified(1);
            }
        }
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) && 
               context.getConfig().getControlFlowObfuscation() != null &&
               context.getConfig().getControlFlowObfuscation().isMethodSplitting();
    }

    private boolean shouldSplitMethod(MethodNode method) {
        // Only split methods with enough instructions
        if (method.instructions.size() < 50) {
            return false;
        }

        // Skip constructors
        if (method.name.equals("<init>") || method.name.equals("<clinit>")) {
            return false;
        }

        // Skip native methods
        if ((method.access & Opcodes.ACC_NATIVE) != 0) {
            return false;
        }

        // Skip abstract methods
        if ((method.access & Opcodes.ACC_ABSTRACT) != 0) {
            return false;
        }

        return true;
    }

    private void splitMethod(ClassNode classNode, MethodNode method, ObfuscationContext context) {
        // Find a good split point (middle of method, avoiding branches)
        int splitPoint = findSplitPoint(method);
        if (splitPoint == -1) {
            return;
        }

        // Extract instructions from split point to end
        InsnList tailInstructions = extractTailInstructions(method, splitPoint);
        if (tailInstructions.size() < 10) {
            return; // Too small to split
        }

        // Create new method for the tail
        String fragmentName = "fragment$" + random.nextInt(10000);
        MethodNode fragmentMethod = createFragmentMethod(method, fragmentName, tailInstructions);

        // Add fragment method to class
        classNode.methods.add(fragmentMethod);

        // Replace tail with call to fragment
        replaceTailWithCall(method, splitPoint, fragmentName);

        logger.debug("Split method {} into {} and {}", method.name, method.name, fragmentName);
    }

    private int findSplitPoint(MethodNode method) {
        InsnList instructions = method.instructions;
        int size = instructions.size();
        int target = size / 2 + random.nextInt(size / 4) - size / 8;

        // Find a safe split point (not in the middle of control flow)
        for (int i = Math.max(1, target - 5); i < Math.min(size - 5, target + 5); i++) {
            AbstractInsnNode insn = instructions.get(i);
            if (isSafeSplitPoint(insn)) {
                return i;
            }
        }

        return -1;
    }

    private boolean isSafeSplitPoint(AbstractInsnNode insn) {
        // Don't split at labels or jumps
        if (insn.getType() == AbstractInsnNode.LABEL || 
            insn.getType() == AbstractInsnNode.JUMP_INSN) {
            return false;
        }

        // Don't split before returns
        if (insn.getOpcode() >= Opcodes.IRETURN && insn.getOpcode() <= Opcodes.RETURN) {
            return false;
        }

        return true;
    }

    private InsnList extractTailInstructions(MethodNode method, int splitPoint) {
        InsnList instructions = method.instructions;
        InsnList tail = new InsnList();

        AbstractInsnNode current = instructions.get(splitPoint);
        while (current != null) {
            tail.add(current.clone(null));
            current = current.getNext();
        }

        return tail;
    }

    private MethodNode createFragmentMethod(MethodNode original, String name, InsnList instructions) {
        MethodNode fragment = new MethodNode(
            original.access & ~Opcodes.ACC_PUBLIC & ~Opcodes.ACC_PROTECTED,
            name,
            original.desc,
            original.signature,
            new String[0],
            new String[0]
        );

        fragment.instructions = instructions;

        return fragment;
    }

    private void replaceTailWithCall(MethodNode method, int splitPoint, String fragmentName) {
        InsnList instructions = method.instructions;
        
        // Remove tail instructions
        AbstractInsnNode current = instructions.get(splitPoint);
        while (current != null) {
            AbstractInsnNode next = current.getNext();
            instructions.remove(current);
            current = next;
        }

        // Insert call to fragment
        InsnList call = new InsnList();
        call.add(new MethodInsnNode(Opcodes.INVOKESTATIC, 
            ((ClassNode) instructions.getFirst()).name, 
            fragmentName, 
            method.desc, 
            false));

        instructions.add(call);
    }
}
