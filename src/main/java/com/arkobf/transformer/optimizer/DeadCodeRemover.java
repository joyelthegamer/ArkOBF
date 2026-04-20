package com.arkobf.transformer.optimizer;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.tree.*;

public class DeadCodeRemover extends AbstractTransformer {

    public DeadCodeRemover() {
        super("dead_code_removal", 45);
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (shouldSkipClass(classNode, context)) {
            return;
        }

        for (MethodNode method : classNode.methods) {
            removeDeadCode(method);
        }
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context);
    }

    private void removeDeadCode(MethodNode method) {
        InsnList instructions = method.instructions;
        int removed = 0;

        // Remove NOP instructions
        for (AbstractInsnNode insn = instructions.getFirst(); insn != null; ) {
            AbstractInsnNode next = insn.getNext();
            if (insn.getOpcode() == org.objectweb.asm.Opcodes.NOP && !isLabelTarget(insn)) {
                instructions.remove(insn);
                removed++;
            }
            insn = next;
        }

        // Remove redundant jumps (jumps that jump to the next instruction)
        for (AbstractInsnNode insn = instructions.getFirst(); insn != null; ) {
            AbstractInsnNode next = insn.getNext();
            if (insn.getType() == AbstractInsnNode.JUMP_INSN) {
                JumpInsnNode jump = (JumpInsnNode) insn;
                if (jump.label == next) {
                    instructions.remove(insn);
                    removed++;
                }
            }
            insn = next;
        }

        if (removed > 0) {
            logger.debug("Removed {} dead code instructions from method: {}", removed, method.name);
        }
    }

    private boolean isLabelTarget(AbstractInsnNode insn) {
        // Check if any jump instructions target this instruction
        // This is a simplified check
        return insn.getType() == AbstractInsnNode.LABEL;
    }
}
