package com.arkobf.transformer.string;

import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.nio.charset.StandardCharsets;

/**
 * Generates a helper class for string decryption
 */
public class StringDecryptorClass implements Opcodes {
    private final String className;
    private final String key;
    private final String algorithm;

    public StringDecryptorClass(String className, String key, String algorithm) {
        this.className = className.replace('.', '/');
        this.key = key;
        this.algorithm = algorithm;
    }

    public byte[] generate() {
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES);

        cw.visit(V11, ACC_PUBLIC | ACC_FINAL, className, null, "java/lang/Object", null);

        // Add key field
        cw.visitField(ACC_PRIVATE | ACC_STATIC | ACC_FINAL, "KEY", "[B", null, null)
            .visitEnd();

        // Add static initializer to set up the key
        generateStaticInitializer(cw);

        // Add decryption method
        generateDecryptMethod(cw);

        cw.visitEnd();

        return cw.toByteArray();
    }

    private void generateStaticInitializer(ClassWriter cw) {
        MethodVisitor mv = cw.visitMethod(ACC_STATIC, "<clinit>", "()V", null, null);
        mv.visitCode();

        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);

        // Create key array
        mv.visitIntInsn(BIPUSH, keyBytes.length);
        mv.visitTypeInsn(ANEWARRAY, "byte");

        for (int i = 0; i < keyBytes.length; i++) {
            mv.visitInsn(DUP);
            mv.visitIntInsn(BIPUSH, i);
            mv.visitIntInsn(BIPUSH, keyBytes[i] & 0xFF);
            mv.visitInsn(BASTORE);
        }

        mv.visitFieldInsn(PUTSTATIC, className, "KEY", "[B");

        mv.visitInsn(RETURN);
        mv.visitMaxs(3, 0);
        mv.visitEnd();
    }

    private void generateDecryptMethod(ClassWriter cw) {
        MethodVisitor mv = cw.visitMethod(ACC_PUBLIC | ACC_STATIC, "decrypt", "([B)[B", null, null);
        mv.visitCode();

        // Decrypt the input array using the key
        // for (int i = 0; i < input.length; i++) {
        //     input[i] ^= KEY[i % KEY.length];
        // }
        // return input;

        // int i = 0
        mv.visitInsn(ICONST_0);
        mv.visitVarInsn(ISTORE, 1);

        // Label for loop start
        org.objectweb.asm.Label loopStart = new org.objectweb.asm.Label();
        mv.visitLabel(loopStart);

        // Check if i < input.length
        mv.visitVarInsn(ILOAD, 1);
        mv.visitVarInsn(ALOAD, 0);
        mv.visitInsn(ARRAYLENGTH);
        org.objectweb.asm.Label loopEnd = new org.objectweb.asm.Label();
        mv.visitJumpInsn(IF_ICMPGE, loopEnd);

        // input[i] ^= KEY[i % KEY.length]
        mv.visitVarInsn(ALOAD, 0);
        mv.visitVarInsn(ILOAD, 1);
        mv.visitVarInsn(ALOAD, 0);
        mv.visitVarInsn(ILOAD, 1);
        mv.visitInsn(BALOAD);

        mv.visitFieldInsn(GETSTATIC, className, "KEY", "[B");
        mv.visitVarInsn(ILOAD, 1);
        mv.visitFieldInsn(GETSTATIC, className, "KEY", "[B");
        mv.visitInsn(ARRAYLENGTH);
        mv.visitInsn(IREM);
        mv.visitInsn(BALOAD);

        mv.visitInsn(IXOR);
        mv.visitInsn(I2B);

        mv.visitInsn(BASTORE);

        // i++
        mv.visitIincInsn(1, 1);

        // Jump back to loop start
        mv.visitJumpInsn(GOTO, loopStart);

        // Loop end label
        mv.visitLabel(loopEnd);

        // Return the decrypted array
        mv.visitVarInsn(ALOAD, 0);
        mv.visitInsn(ARETURN);

        mv.visitMaxs(4, 2);
        mv.visitEnd();
    }
}
