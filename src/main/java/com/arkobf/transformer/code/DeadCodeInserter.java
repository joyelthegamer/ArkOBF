package com.arkobf.transformer.code;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.Random;

public class DeadCodeInserter extends AbstractTransformer {
    private final Random random;

    public DeadCodeInserter() {
        super("dead_code_insertion", 181);
        this.random = new Random();
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (context.getConfig().getCodeTransformation() == null ||
            !context.getConfig().getCodeTransformation().isDeadCodeInsertion()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        for (MethodNode method : classNode.methods) {
            if (method.instructions.size() > 10) {
                insertDeadCode(method, context);
            }
        }
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) &&
               context.getConfig().getCodeTransformation() != null &&
               context.getConfig().getCodeTransformation().isDeadCodeInsertion();
    }

    private void insertDeadCode(MethodNode method, ObfuscationContext context) {
        InsnList instructions = method.instructions;
        int insertCount = Math.min(3, instructions.size() / 15);

        for (int i = 0; i < insertCount; i++) {
            AbstractInsnNode insertPoint = findInsertionPoint(instructions);
            if (insertPoint != null) {
                insertDeadCodeAt(method, insertPoint);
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

    private void insertDeadCodeAt(MethodNode method, AbstractInsnNode insertPoint) {
        InsnList deadCode = generateDeadCode();

        method.instructions.insertBefore(insertPoint, deadCode);

        logger.debug("Inserted dead code in method: {}", method.name);
    }

    private InsnList generateDeadCode() {
        InsnList deadCode = new InsnList();

        // Generate some useless operations
        int pattern = random.nextInt(5);

        switch (pattern) {
            case 0:
                // Load and discard a value
                deadCode.add(new InsnNode(Opcodes.ICONST_0));
                deadCode.add(new InsnNode(Opcodes.POP));
                break;
            case 1:
                // Arithmetic with no effect
                deadCode.add(new InsnNode(Opcodes.ICONST_1));
                deadCode.add(new InsnNode(Opcodes.ICONST_0));
                deadCode.add(new InsnNode(Opcodes.IADD));
                deadCode.add(new InsnNode(Opcodes.POP));
                break;
            case 2:
                // Multiply by 1
                deadCode.add(new InsnNode(Opcodes.ICONST_1));
                deadCode.add(new InsnNode(Opcodes.ICONST_1));
                deadCode.add(new InsnNode(Opcodes.IMUL));
                deadCode.add(new InsnNode(Opcodes.POP));
                break;
            case 3:
                // XOR with 0
                deadCode.add(new InsnNode(Opcodes.ICONST_5));
                deadCode.add(new InsnNode(Opcodes.ICONST_0));
                deadCode.add(new InsnNode(Opcodes.IXOR));
                deadCode.add(new InsnNode(Opcodes.POP));
                break;
            case 4:
                // Multiple useless operations
                deadCode.add(new InsnNode(Opcodes.ICONST_2));
                deadCode.add(new InsnNode(Opcodes.ICONST_3));
                deadCode.add(new InsnNode(Opcodes.IADD));
                deadCode.add(new InsnNode(Opcodes.ICONST_5));
                deadCode.add(new InsnNode(Opcodes.ISUB));
                deadCode.add(new InsnNode(Opcodes.POP));
                break;
        }

        return deadCode;
    }
}
