package com.arkobf.transformer.controlflow;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.tree.*;

import java.util.Random;

public class JumpInserter extends AbstractTransformer {
    private final Random random;

    public JumpInserter() {
        super("jump_inserter", 202);
        this.random = new Random();
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (!context.getConfig().getControlFlowObfuscation().isJumpInsertion()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        for (MethodNode method : classNode.methods) {
            if (method.instructions.size() > 20) {
                insertJumps(method, context);
            }
        }
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) && 
               context.getConfig().getControlFlowObfuscation() != null &&
               context.getConfig().getControlFlowObfuscation().isJumpInsertion();
    }

    private void insertJumps(MethodNode method, ObfuscationContext context) {
        InsnList instructions = method.instructions;
        int jumpCount = Math.min(5, instructions.size() / 30);

        for (int i = 0; i < jumpCount; i++) {
            AbstractInsnNode target = findInsertionPoint(instructions);
            if (target != null) {
                insertRedundantJump(method, target, context);
                context.getStatistics().addControlFlowsModified(1);
            }
        }
    }

    private AbstractInsnNode findInsertionPoint(InsnList instructions) {
        java.util.List<AbstractInsnNode> candidates = new java.util.ArrayList<>();
        
        for (AbstractInsnNode insn = instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (isSafeInsertionPoint(insn)) {
                candidates.add(insn);
            }
        }
        
        if (candidates.isEmpty()) {
            return null;
        }
        
        return candidates.get(random.nextInt(candidates.size()));
    }

    private boolean isSafeInsertionPoint(AbstractInsnNode insn) {
        // Don't insert at labels
        if (insn.getType() == AbstractInsnNode.LABEL) {
            return false;
        }

        // Don't insert at jump targets
        if (insn.getType() == AbstractInsnNode.JUMP_INSN) {
            return false;
        }

        // Don't insert before returns
        int opcode = insn.getOpcode();
        if (opcode >= org.objectweb.asm.Opcodes.IRETURN && opcode <= org.objectweb.asm.Opcodes.RETURN) {
            return false;
        }

        return true;
    }

    private void insertRedundantJump(MethodNode method, AbstractInsnNode target, ObfuscationContext context) {
        // Create a goto that jumps to the next instruction (redundant)
        LabelNode afterJump = new LabelNode();
        
        InsnList jumpList = new InsnList();
        jumpList.add(new org.objectweb.asm.tree.JumpInsnNode(org.objectweb.asm.Opcodes.GOTO, afterJump));
        jumpList.add(new org.objectweb.asm.tree.InsnNode(org.objectweb.asm.Opcodes.NOP));
        jumpList.add(afterJump);
        
        method.instructions.insertBefore(target, jumpList);
        logger.debug("Inserted redundant jump in method: {}", method.name);
    }
}
