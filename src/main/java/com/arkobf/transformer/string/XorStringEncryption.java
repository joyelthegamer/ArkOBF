package com.arkobf.transformer.string;

import com.arkobf.core.ObfuscationContext;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.nio.charset.StandardCharsets;

public class XorStringEncryption extends StringEncryptor {
    public XorStringEncryption() {
        super();
        setName("xor_string_encryption");
        setPriority(151);
    }

    @Override
    protected void encryptString(MethodNode method, LdcInsnNode ldc, String value,
                                   String algorithm, String key, ObfuscationContext context) {
        if (!algorithm.equalsIgnoreCase("xor")) {
            return;
        }

        byte[] encrypted = xorEncrypt(value, key);
        InsnList decryptionCall = createXorDecryption(encrypted, key);

        method.instructions.insertBefore(ldc, decryptionCall);
        method.instructions.remove(ldc);

        context.getStatistics().addStringsEncrypted(1);
        logger.debug("XOR encrypted string of length {} in method: {}", value.length(), method.name);
    }

    private byte[] xorEncrypt(String value, String key) {
        byte[] input = value.getBytes(StandardCharsets.UTF_8);
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        byte[] output = new byte[input.length];

        for (int i = 0; i < input.length; i++) {
            output[i] = (byte) (input[i] ^ keyBytes[i % keyBytes.length]);
        }

        return output;
    }

    private InsnList createXorDecryption(byte[] encrypted, String key) {
        InsnList instructions = new InsnList();
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);

        // Create byte array
        instructions.add(new IntInsnNode(Opcodes.BIPUSH, encrypted.length));
        instructions.add(new TypeInsnNode(Opcodes.ANEWARRAY, "byte"));

        // Fill array with encrypted bytes and XOR decrypt inline
        for (int i = 0; i < encrypted.length; i++) {
            instructions.add(new InsnNode(Opcodes.DUP));
            instructions.add(new IntInsnNode(Opcodes.BIPUSH, i));
            instructions.add(new IntInsnNode(Opcodes.BIPUSH, encrypted[i] & 0xFF));
            instructions.add(new IntInsnNode(Opcodes.BIPUSH, keyBytes[i % keyBytes.length] & 0xFF));
            instructions.add(new InsnNode(Opcodes.IXOR));
            instructions.add(new InsnNode(Opcodes.I2B));
            instructions.add(new InsnNode(Opcodes.BASTORE));
        }

        // Create String from byte array
        instructions.add(new TypeInsnNode(Opcodes.NEW, "java/lang/String"));
        instructions.add(new InsnNode(Opcodes.DUP_X1));
        instructions.add(new InsnNode(Opcodes.SWAP));
        instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,
            "java/lang/String", "<init>", "([B)V", false));

        return instructions;
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) &&
               "xor".equalsIgnoreCase(context.getConfig().getStringEncryption().getAlgorithm());
    }
}
