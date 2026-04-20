package com.arkobf.transformer.optimizer;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

public class ConstantFolder extends AbstractTransformer {

    public ConstantFolder() {
        super("constant_folder", 40);
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (shouldSkipClass(classNode, context)) {
            return;
        }

        for (MethodNode method : classNode.methods) {
            foldConstants(method);
        }
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context);
    }

    private void foldConstants(MethodNode method) {
        InsnList instructions = method.instructions;

        for (AbstractInsnNode insn = instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (isBinaryOperation(insn)) {
                foldBinaryOperation(method, (AbstractInsnNode) insn);
            }
        }
    }

    private boolean isBinaryOperation(AbstractInsnNode insn) {
        int opcode = insn.getOpcode();
        return opcode >= Opcodes.IADD && opcode <= Opcodes.LXOR;
    }

    private void foldBinaryOperation(MethodNode method, AbstractInsnNode insn) {
        // Check if we have two constants before this operation
        AbstractInsnNode prev1 = insn.getPrevious();
        if (prev1 == null) return;

        AbstractInsnNode prev2 = prev1.getPrevious();
        if (prev2 == null) return;

        // Check if both previous instructions are constant loads
        if (!isConstantLoad(prev1) || !isConstantLoad(prev2)) {
            return;
        }

        // Get the constant values
        int value1 = getConstantValue(prev1);
        int value2 = getConstantValue(prev2);

        // Compute the result
        int result = computeBinaryOperation(insn.getOpcode(), value1, value2);

        // Replace the three instructions with the result
        InsnList replacement = new InsnList();
        if (result >= -1 && result <= 5) {
            replacement.add(getSingleByteConstantInstruction(result));
        } else if (result >= Byte.MIN_VALUE && result <= Byte.MAX_VALUE) {
            replacement.add(new IntInsnNode(Opcodes.BIPUSH, result));
        } else if (result >= Short.MIN_VALUE && result <= Short.MAX_VALUE) {
            replacement.add(new IntInsnNode(Opcodes.SIPUSH, result));
        } else {
            replacement.add(new LdcInsnNode(result));
        }

        method.instructions.remove(prev2);
        method.instructions.remove(prev1);
        method.instructions.insertBefore(insn, replacement);
        method.instructions.remove(insn);
    }

    private boolean isConstantLoad(AbstractInsnNode insn) {
        int opcode = insn.getOpcode();
        return opcode == Opcodes.ICONST_M1 || opcode == Opcodes.ICONST_0 ||
               opcode == Opcodes.ICONST_1 || opcode == Opcodes.ICONST_2 ||
               opcode == Opcodes.ICONST_3 || opcode == Opcodes.ICONST_4 ||
               opcode == Opcodes.ICONST_5 || opcode == Opcodes.BIPUSH ||
               opcode == Opcodes.SIPUSH || insn.getType() == AbstractInsnNode.LDC_INSN;
    }

    private int getConstantValue(AbstractInsnNode insn) {
        int opcode = insn.getOpcode();
        if (opcode >= Opcodes.ICONST_M1 && opcode <= Opcodes.ICONST_5) {
            return opcode - Opcodes.ICONST_0;
        } else if (opcode == Opcodes.BIPUSH || opcode == Opcodes.SIPUSH) {
            return ((IntInsnNode) insn).value;
        } else if (insn.getType() == AbstractInsnNode.LDC_INSN) {
            Object cst = ((LdcInsnNode) insn).cst;
            if (cst instanceof Integer) {
                return (Integer) cst;
            }
        }
        return 0;
    }

    private int computeBinaryOperation(int opcode, int value1, int value2) {
        switch (opcode) {
            case Opcodes.IADD: return value1 + value2;
            case Opcodes.ISUB: return value1 - value2;
            case Opcodes.IMUL: return value1 * value2;
            case Opcodes.IDIV: return value2 != 0 ? value1 / value2 : 0;
            case Opcodes.IREM: return value2 != 0 ? value1 % value2 : 0;
            case Opcodes.ISHL: return value1 << value2;
            case Opcodes.ISHR: return value1 >> value2;
            case Opcodes.IUSHR: return value1 >>> value2;
            case Opcodes.IAND: return value1 & value2;
            case Opcodes.IOR: return value1 | value2;
            case Opcodes.IXOR: return value1 ^ value2;
            default: return 0;
        }
    }

    private AbstractInsnNode getSingleByteConstantInstruction(int value) {
        switch (value) {
            case -1: return new InsnNode(Opcodes.ICONST_M1);
            case 0: return new InsnNode(Opcodes.ICONST_0);
            case 1: return new InsnNode(Opcodes.ICONST_1);
            case 2: return new InsnNode(Opcodes.ICONST_2);
            case 3: return new InsnNode(Opcodes.ICONST_3);
            case 4: return new InsnNode(Opcodes.ICONST_4);
            case 5: return new InsnNode(Opcodes.ICONST_5);
            default: return new InsnNode(Opcodes.NOP);
        }
    }
}
