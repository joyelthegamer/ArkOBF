package com.arkobf.transformer.string;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

public class StringEncryptor extends AbstractTransformer {

    public StringEncryptor() {
        super("string_encryption", 150);
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (!context.getConfig().getStringEncryption().isEnabled()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        for (MethodNode method : classNode.methods) {
            encryptStrings(method, context);
        }
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) && 
               context.getConfig().getStringEncryption() != null &&
               context.getConfig().getStringEncryption().isEnabled();
    }

    protected void encryptStrings(MethodNode method, ObfuscationContext context) {
        String algorithm = context.getConfig().getStringEncryption().getAlgorithm();
        int minLength = context.getConfig().getStringEncryption().getMinLength();
        String key = context.getConfig().getStringEncryption().getKey();

        for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn.getType() == AbstractInsnNode.LDC_INSN) {
                LdcInsnNode ldc = (LdcInsnNode) insn;
                if (ldc.cst instanceof String) {
                    String value = (String) ldc.cst;
                    if (value.length() >= minLength && !value.isEmpty()) {
                        encryptString(method, ldc, value, algorithm, key, context);
                    }
                }
            }
        }
    }

    protected void encryptString(MethodNode method, LdcInsnNode ldc, String value, 
                                  String algorithm, String key, ObfuscationContext context) {
        byte[] encrypted = encrypt(value, algorithm, key);

        // Replace LDC string with call to decryption method
        InsnList decryptionCall = createDecryptionCall(encrypted, algorithm);

        method.instructions.insertBefore(ldc, decryptionCall);
        method.instructions.remove(ldc);

        context.getStatistics().addStringsEncrypted(1);
        logger.debug("Encrypted string of length {} in method: {}", value.length(), method.name);
    }

    protected byte[] encrypt(String value, String algorithm, String key) {
        if (algorithm.equalsIgnoreCase("xor")) {
            return xorEncrypt(value, key);
        } else if (algorithm.equalsIgnoreCase("aes")) {
            return aesEncrypt(value, key);
        }
        return xorEncrypt(value, key);
    }

    private byte[] xorEncrypt(String value, String key) {
        byte[] input = value.getBytes();
        byte[] keyBytes = key.getBytes();
        byte[] output = new byte[input.length];

        for (int i = 0; i < input.length; i++) {
            output[i] = (byte) (input[i] ^ keyBytes[i % keyBytes.length]);
        }

        return output;
    }

    private byte[] aesEncrypt(String value, String key) {
        // Simplified AES-like encryption (use proper AES in production)
        return xorEncrypt(value, key);
    }

    private InsnList createDecryptionCall(byte[] encrypted, String algorithm) {
        InsnList instructions = new InsnList();

        // Push encrypted bytes as array
        instructions.add(new IntInsnNode(Opcodes.BIPUSH, encrypted.length));
        instructions.add(new TypeInsnNode(Opcodes.ANEWARRAY, "byte"));

        for (int i = 0; i < encrypted.length; i++) {
            instructions.add(new InsnNode(Opcodes.DUP));
            instructions.add(new IntInsnNode(Opcodes.BIPUSH, i));
            instructions.add(new IntInsnNode(Opcodes.BIPUSH, encrypted[i] & 0xFF));
            instructions.add(new InsnNode(Opcodes.BASTORE));
        }

        // Call decryption method (this would be a helper method we'd add)
        // For now, we'll just convert back to string directly
        instructions.add(new TypeInsnNode(Opcodes.NEW, "java/lang/String"));
        instructions.add(new InsnNode(Opcodes.DUP_X1));
        instructions.add(new InsnNode(Opcodes.SWAP));
        instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, 
            "java/lang/String", "<init>", "([B)V", false));

        return instructions;
    }
}
