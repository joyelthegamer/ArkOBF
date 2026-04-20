package com.arkobf.transformer.controlflow;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.Random;

public class LoopObfuscator extends AbstractTransformer {
    private final Random random;

    public LoopObfuscator() {
        super("loop_obfuscator", 204);
        this.random = new Random();
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (!context.getConfig().getControlFlowObfuscation().isLoopObfuscation()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        for (MethodNode method : classNode.methods) {
            transformLoops(method, context);
        }
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) && 
               context.getConfig().getControlFlowObfuscation() != null &&
               context.getConfig().getControlFlowObfuscation().isLoopObfuscation();
    }

    private void transformLoops(MethodNode method, ObfuscationContext context) {
        InsnList instructions = method.instructions;

        for (AbstractInsnNode insn = instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (isBackwardJump(insn)) {
                JumpInsnNode jumpInsn = (JumpInsnNode) insn;
                obfuscateLoop(method, jumpInsn, context);
                context.getStatistics().addControlFlowsModified(1);
            }
        }
    }

    private boolean isBackwardJump(AbstractInsnNode insn) {
        if (insn.getType() == AbstractInsnNode.JUMP_INSN) {
            JumpInsnNode jump = (JumpInsnNode) insn;
            // Check if jump goes backward (label appears before the jump)
            for (AbstractInsnNode node = instructionsBefore(jump); node != null; node = node.getPrevious()) {
                if (node == jump.label) {
                    return true;
                }
            }
        }
        return false;
    }

    private AbstractInsnNode instructionsBefore(JumpInsnNode jump) {
        return jump.getPrevious();
    }

    private void obfuscateLoop(MethodNode method, JumpInsnNode loopJump, ObfuscationContext context) {
        // Insert redundant loop variable modifications
        InsnList obfuscation = new InsnList();

        // Insert some useless operations before the jump
        obfuscation.add(new InsnNode(Opcodes.ICONST_0));
        obfuscation.add(new InsnNode(Opcodes.ISTORE));
        obfuscation.add(new IntInsnNode(Opcodes.ILOAD, random.nextInt(10) + 1));
        obfuscation.add(new InsnNode(Opcodes.POP));

        // Also insert at the loop target
        InsnList targetObfuscation = new InsnList();
        targetObfuscation.add(new InsnNode(Opcodes.NOP));

        method.instructions.insertBefore(loopJump, obfuscation);
        method.instructions.insert(loopJump.label, targetObfuscation);

        logger.debug("Obfuscated loop in method: {}", method.name);
    }
}
