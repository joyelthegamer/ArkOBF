package com.arkobf.transformer.code;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.Random;

public class CodeSplitter extends AbstractTransformer {
    private final Random random;

    public CodeSplitter() {
        super("code_splitter", 180);
        this.random = new Random();
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (context.getConfig().getCodeTransformation() == null ||
            !context.getConfig().getCodeTransformation().isCodeSplitting()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        for (MethodNode method : classNode.methods) {
            if (method.instructions.size() > 30) {
                splitCode(method, context);
            }
        }
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) &&
               context.getConfig().getCodeTransformation() != null &&
               context.getConfig().getCodeTransformation().isCodeSplitting();
    }

    private void splitCode(MethodNode method, ObfuscationContext context) {
        InsnList instructions = method.instructions;
        int splitCount = Math.min(2, instructions.size() / 20);

        for (int i = 0; i < splitCount; i++) {
            AbstractInsnNode splitPoint = findSplitPoint(instructions);
            if (splitPoint != null) {
                insertGotoSplit(method, splitPoint);
                context.getStatistics().addControlFlowsModified(1);
            }
        }
    }

    private AbstractInsnNode findSplitPoint(InsnList instructions) {
        java.util.List<AbstractInsnNode> candidates = new java.util.ArrayList<>();

        for (AbstractInsnNode insn = instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (isSafeSplitPoint(insn)) {
                candidates.add(insn);
            }
        }

        if (candidates.isEmpty()) {
            return null;
        }

        return candidates.get(random.nextInt(candidates.size()));
    }

    private boolean isSafeSplitPoint(AbstractInsnNode insn) {
        // Don't split at labels or jumps
        if (insn.getType() == AbstractInsnNode.LABEL ||
            insn.getType() == AbstractInsnNode.JUMP_INSN) {
            return false;
        }

        // Don't split before returns
        int opcode = insn.getOpcode();
        if (opcode >= Opcodes.IRETURN && opcode <= Opcodes.RETURN) {
            return false;
        }

        return true;
    }

    private void insertGotoSplit(MethodNode method, AbstractInsnNode splitPoint) {
        LabelNode continueLabel = new LabelNode();

        InsnList split = new InsnList();
        split.add(new JumpInsnNode(Opcodes.GOTO, continueLabel));
        split.add(new InsnNode(Opcodes.NOP));
        split.add(continueLabel);

        method.instructions.insertBefore(splitPoint, split);

        logger.debug("Inserted code split in method: {}", method.name);
    }
}
