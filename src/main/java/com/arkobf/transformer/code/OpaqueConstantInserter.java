package com.arkobf.transformer.code;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.Random;

public class OpaqueConstantInserter extends AbstractTransformer {
    private final Random random;

    public OpaqueConstantInserter() {
        super("opaque_constant_inserter", 182);
        this.random = new Random();
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (context.getConfig().getCodeTransformation() == null ||
            !context.getConfig().getCodeTransformation().isOpaqueConstants()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        for (MethodNode method : classNode.methods) {
            if (method.instructions.size() > 10) {
                insertOpaqueConstants(method, context);
            }
        }
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) &&
               context.getConfig().getCodeTransformation() != null &&
               context.getConfig().getCodeTransformation().isOpaqueConstants();
    }

    private void insertOpaqueConstants(MethodNode method, ObfuscationContext context) {
        InsnList instructions = method.instructions;
        int insertCount = Math.min(2, instructions.size() / 20);

        for (int i = 0; i < insertCount; i++) {
            AbstractInsnNode insertPoint = findInsertionPoint(instructions);
            if (insertPoint != null) {
                insertOpaqueConstantAt(method, insertPoint);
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

    private void insertOpaqueConstantAt(MethodNode method, AbstractInsnNode insertPoint) {
        InsnList opaqueConstant = generateOpaqueConstant();

        method.instructions.insertBefore(insertPoint, opaqueConstant);

        logger.debug("Inserted opaque constant in method: {}", method.name);
    }

    private InsnList generateOpaqueConstant() {
        InsnList opaque = new InsnList();

        // Generate opaque constant: x * 1 + 0 = x (where x is always 0)
        // This evaluates to 0 but obscures it
        opaque.add(new InsnNode(Opcodes.ICONST_0));
        opaque.add(new InsnNode(Opcodes.ICONST_1));
        opaque.add(new InsnNode(Opcodes.IMUL));
        opaque.add(new InsnNode(Opcodes.ICONST_0));
        opaque.add(new InsnNode(Opcodes.IADD));
        opaque.add(new InsnNode(Opcodes.POP));

        return opaque;
    }
}
