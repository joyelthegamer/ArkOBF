package com.arkobf.transformer.flow;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.Random;

public class FlowFlattener extends AbstractTransformer {
    private final Random random;

    public FlowFlattener() {
        super("flow_flattener", 220);
        this.random = new Random();
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (context.getConfig().getFlowAnalysis() == null ||
            !context.getConfig().getFlowAnalysis().isFlowFlattening()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        for (MethodNode method : classNode.methods) {
            if (method.instructions.size() > 20) {
                flattenFlow(method, context);
            }
        }
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) &&
               context.getConfig().getFlowAnalysis() != null &&
               context.getConfig().getFlowAnalysis().isFlowFlattening();
    }

    private void flattenFlow(MethodNode method, ObfuscationContext context) {
        // Simple flow flattening: insert jumps that make the flow harder to follow
        InsnList instructions = method.instructions;
        int jumpCount = Math.min(3, instructions.size() / 15);

        for (int i = 0; i < jumpCount; i++) {
            AbstractInsnNode target = findInsertionPoint(instructions);
            if (target != null) {
                insertFlowDisruption(method, target);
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
        // Don't insert at labels or jump targets
        if (insn.getType() == AbstractInsnNode.LABEL ||
            insn.getType() == AbstractInsnNode.JUMP_INSN) {
            return false;
        }

        // Don't insert before returns
        int opcode = insn.getOpcode();
        if (opcode >= Opcodes.IRETURN && opcode <= Opcodes.RETURN) {
            return false;
        }

        return true;
    }

    private void insertFlowDisruption(MethodNode method, AbstractInsnNode target) {
        // Create a jump that goes to a label, then back
        LabelNode afterLabel = new LabelNode();
        LabelNode middleLabel = new LabelNode();

        InsnList disruption = new InsnList();
        disruption.add(new JumpInsnNode(Opcodes.GOTO, middleLabel));
        disruption.add(new InsnNode(Opcodes.NOP));
        disruption.add(middleLabel);
        disruption.add(new JumpInsnNode(Opcodes.GOTO, afterLabel));
        disruption.add(new InsnNode(Opcodes.NOP));
        disruption.add(afterLabel);

        method.instructions.insertBefore(target, disruption);

        logger.debug("Inserted flow disruption in method: {}", method.name);
    }
}
