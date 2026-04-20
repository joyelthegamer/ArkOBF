package com.arkobf.util;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.List;

public class BytecodeUtils {

    public static boolean isConstructor(MethodNode method) {
        return method.name.equals("<init>");
    }

    public static boolean isStaticInitializer(MethodNode method) {
        return method.name.equals("<clinit>");
    }

    public static boolean isMainMethod(MethodNode method) {
        return method.name.equals("main") && method.desc.equals("([Ljava/lang/String;)V");
    }

    public static boolean isPublic(MethodNode method) {
        return (method.access & Opcodes.ACC_PUBLIC) != 0;
    }

    public static boolean isPrivate(MethodNode method) {
        return (method.access & Opcodes.ACC_PRIVATE) != 0;
    }

    public static boolean isProtected(MethodNode method) {
        return (method.access & Opcodes.ACC_PROTECTED) != 0;
    }

    public static boolean isStatic(MethodNode method) {
        return (method.access & Opcodes.ACC_STATIC) != 0;
    }

    public static boolean isFinal(MethodNode method) {
        return (method.access & Opcodes.ACC_FINAL) != 0;
    }

    public static boolean isSynchronized(MethodNode method) {
        return (method.access & Opcodes.ACC_SYNCHRONIZED) != 0;
    }

    public static boolean isNative(MethodNode method) {
        return (method.access & Opcodes.ACC_NATIVE) != 0;
    }

    public static boolean isAbstract(MethodNode method) {
        return (method.access & Opcodes.ACC_ABSTRACT) != 0;
    }

    public static int getParameterCount(String methodDesc) {
        int count = 0;
        String params = methodDesc.substring(1, methodDesc.indexOf(')'));

        for (int i = 0; i < params.length(); i++) {
            char c = params.charAt(i);
            switch (c) {
                case 'J':
                case 'D':
                    count += 2; // long and double take 2 slots
                    break;
                case 'L':
                    count++;
                    while (i < params.length() && params.charAt(i) != ';') {
                        i++;
                    }
                    break;
                case '[':
                    count++;
                    while (i < params.length() && params.charAt(i) == '[') {
                        i++;
                    }
                    if (params.charAt(i) == 'L') {
                        while (i < params.length() && params.charAt(i) != ';') {
                            i++;
                        }
                    }
                    break;
                default:
                    count++;
            }
        }

        return count;
    }

    public static String getReturnType(String methodDesc) {
        int returnIndex = methodDesc.indexOf(')') + 1;
        return methodDesc.substring(returnIndex);
    }

    public static boolean isPrimitiveType(String desc) {
        return desc.equals("Z") || desc.equals("B") || desc.equals("C") ||
               desc.equals("S") || desc.equals("I") || desc.equals("J") ||
               desc.equals("F") || desc.equals("D") || desc.equals("V");
    }

    public static String getPrimitiveName(String desc) {
        switch (desc) {
            case "Z": return "boolean";
            case "B": return "byte";
            case "C": return "char";
            case "S": return "short";
            case "I": return "int";
            case "J": return "long";
            case "F": return "float";
            case "D": return "double";
            case "V": return "void";
            default: return desc;
        }
    }

    public static boolean hasTryCatchBlocks(MethodNode method) {
        return method.tryCatchBlocks != null && !method.tryCatchBlocks.isEmpty();
    }

    public static int getInstructionCount(MethodNode method) {
        return method.instructions.size();
    }

    public static boolean isThrowInstruction(AbstractInsnNode insn) {
        return insn.getOpcode() == Opcodes.ATHROW;
    }

    public static boolean isReturnInstruction(AbstractInsnNode insn) {
        int opcode = insn.getOpcode();
        return opcode >= Opcodes.IRETURN && opcode <= Opcodes.RETURN;
    }

    public static boolean isJumpInstruction(AbstractInsnNode insn) {
        return insn.getType() == AbstractInsnNode.JUMP_INSN;
    }

    public static boolean isLabel(AbstractInsnNode insn) {
        return insn.getType() == AbstractInsnNode.LABEL;
    }

    public static boolean isLineNumber(AbstractInsnNode insn) {
        return insn.getType() == AbstractInsnNode.LINE;
    }

    public static boolean isLoadInstruction(AbstractInsnNode insn) {
        int opcode = insn.getOpcode();
        return opcode >= Opcodes.ILOAD && opcode <= Opcodes.ALOAD;
    }

    public static boolean isStoreInstruction(AbstractInsnNode insn) {
        int opcode = insn.getOpcode();
        return opcode >= Opcodes.ISTORE && opcode <= Opcodes.ASTORE;
    }
}
