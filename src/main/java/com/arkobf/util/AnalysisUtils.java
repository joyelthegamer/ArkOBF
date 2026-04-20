package com.arkobf.util;

import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.HashSet;
import java.util.Set;

public class AnalysisUtils {

    public static boolean usesReflection(ClassNode classNode) {
        for (MethodNode method : classNode.methods) {
            if (usesReflection(method)) {
                return true;
            }
        }
        return false;
    }

    public static boolean usesReflection(MethodNode method) {
        // Check for calls to Class.forName(), Method.invoke(), Field.get/set(), etc.
        String[] reflectionSignatures = {
            "java/lang/Class.forName",
            "java/lang/Class.getMethod",
            "java/lang/Class.getDeclaredMethod",
            "java/lang/Class.getField",
            "java/lang/Class.getDeclaredField",
            "java/lang/reflect/Method.invoke",
            "java/lang/reflect/Field.get",
            "java/lang/reflect/Field.set",
            "java/lang/reflect/Field.getInt",
            "java/lang/reflect/Field.setInt",
            "java/lang/reflect/Constructor.newInstance"
        };

        for (String signature : reflectionSignatures) {
            if (methodContainsCall(method, signature)) {
                return true;
            }
        }

        return false;
    }

    public static boolean methodContainsCall(MethodNode method, String methodSignature) {
        String[] parts = methodSignature.split("\\.");
        String className = parts[0].replace('.', '/');
        String methodName = parts[1];

        for (var insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn.getType() == org.objectweb.asm.tree.AbstractInsnNode.METHOD_INSN) {
                var methodInsn = (org.objectweb.asm.tree.MethodInsnNode) insn;
                if (methodInsn.owner.equals(className) && methodInsn.name.equals(methodName)) {
                    return true;
                }
            }
        }

        return false;
    }

    public static Set<String> getReferencedClasses(ClassNode classNode) {
        Set<String> referencedClasses = new HashSet<>();

        for (MethodNode method : classNode.methods) {
            referencedClasses.addAll(getReferencedClasses(method));
        }

        return referencedClasses;
    }

    public static Set<String> getReferencedClasses(MethodNode method) {
        Set<String> referencedClasses = new HashSet<>();

        for (var insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn.getType() == org.objectweb.asm.tree.AbstractInsnNode.METHOD_INSN) {
                var methodInsn = (org.objectweb.asm.tree.MethodInsnNode) insn;
                referencedClasses.add(methodInsn.owner);
            } else if (insn.getType() == org.objectweb.asm.tree.AbstractInsnNode.FIELD_INSN) {
                var fieldInsn = (org.objectweb.asm.tree.FieldInsnNode) insn;
                referencedClasses.add(fieldInsn.owner);
            } else if (insn.getType() == org.objectweb.asm.tree.AbstractInsnNode.TYPE_INSN) {
                var typeInsn = (org.objectweb.asm.tree.TypeInsnNode) insn;
                referencedClasses.add(typeInsn.desc);
            } else if (insn.getType() == org.objectweb.asm.tree.AbstractInsnNode.LDC_INSN) {
                var ldc = (org.objectweb.asm.tree.LdcInsnNode) insn;
                if (ldc.cst instanceof org.objectweb.asm.Type) {
                    referencedClasses.add(((org.objectweb.asm.Type) ldc.cst).getInternalName());
                }
            }
        }

        return referencedClasses;
    }

    public static boolean hasNativeMethods(ClassNode classNode) {
        for (MethodNode method : classNode.methods) {
            if (BytecodeUtils.isNative(method)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isSerializable(ClassNode classNode) {
        if (classNode.interfaces != null) {
            for (String iface : classNode.interfaces) {
                if (iface.equals("java/io/Serializable")) {
                    return true;
                }
            }
        }
        return false;
    }
}
