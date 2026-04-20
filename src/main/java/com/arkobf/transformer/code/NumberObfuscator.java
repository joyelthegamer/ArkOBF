package com.arkobf.transformer.code;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.Random;

public class NumberObfuscator extends AbstractTransformer {
    private final Random random;

    public NumberObfuscator() {
        super("number_obfuscation", 183);
        this.random = new Random();
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (context.getConfig().getCodeTransformation() == null ||
            !context.getConfig().getCodeTransformation().isNumberObfuscation()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        for (MethodNode method : classNode.methods) {
            obfuscateNumbers(method, context);
        }
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) &&
               context.getConfig().getCodeTransformation() != null &&
               context.getConfig().getCodeTransformation().isNumberObfuscation();
    }

    private void obfuscateNumbers(MethodNode method, ObfuscationContext context) {
        InsnList instructions = method.instructions;

        for (AbstractInsnNode insn = instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn.getType() == AbstractInsnNode.LDC_INSN) {
                LdcInsnNode ldc = (LdcInsnNode) insn;
                if (ldc.cst instanceof Integer) {
                    int value = (Integer) ldc.cst;
                    if (canObfuscate(value)) {
                        obfuscateNumber(method, ldc, value);
                    }
                }
            } else if (isSingleByteConstant(insn)) {
                int value = getSingleByteConstantValue(insn);
                if (canObfuscate(value)) {
                    obfuscateSingleByteConstant(method, insn, value);
                }
            }
        }
    }

    private boolean canObfuscate(int value) {
        // Don't obfuscate -1, 0, 1 as they're too common
        return value < -1 || value > 1;
    }

    private boolean isSingleByteConstant(AbstractInsnNode insn) {
        int opcode = insn.getOpcode();
        return opcode >= Opcodes.ICONST_M1 && opcode <= Opcodes.ICONST_5;
    }

    private int getSingleByteConstantValue(AbstractInsnNode insn) {
        return insn.getOpcode() - Opcodes.ICONST_0;
    }

    private void obfuscateNumber(MethodNode method, LdcInsnNode ldc, int value) {
        InsnList obfuscated = generateObfuscatedNumber(value);

        method.instructions.insertBefore(ldc, obfuscated);
        method.instructions.remove(ldc);

        logger.debug("Obfuscated number {} in method: {}", value, method.name);
    }

    private void obfuscateSingleByteConstant(MethodNode method, AbstractInsnNode insn, int value) {
        InsnList obfuscated = generateObfuscatedNumber(value);

        method.instructions.insertBefore(insn, obfuscated);
        method.instructions.remove(insn);
    }

    private InsnList generateObfuscatedNumber(int value) {
        InsnList instructions = new InsnList();

        // Generate obfuscated expression that evaluates to 'value'
        // For example: value = (a + b) - c where a + b - c = value
        int a = random.nextInt(100);
        int b = random.nextInt(100);
        int c = a + b - value;

        instructions.add(new IntInsnNode(Opcodes.BIPUSH, a));
        instructions.add(new IntInsnNode(Opcodes.BIPUSH, b));
        instructions.add(new InsnNode(Opcodes.IADD));
        instructions.add(new IntInsnNode(Opcodes.BIPUSH, c));
        instructions.add(new InsnNode(Opcodes.ISUB));

        return instructions;
    }
}
