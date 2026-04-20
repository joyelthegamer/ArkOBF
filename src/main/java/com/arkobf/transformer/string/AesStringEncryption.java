package com.arkobf.transformer.string;

import com.arkobf.core.ObfuscationContext;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodNode;

public class AesStringEncryption extends StringEncryptor {
    public AesStringEncryption() {
        super();
        setName("aes_string_encryption");
        setPriority(152);
    }

    @Override
    protected void encryptString(MethodNode method, LdcInsnNode ldc, String value,
                                   String algorithm, String key, ObfuscationContext context) {
        if (!algorithm.equalsIgnoreCase("aes")) {
            return;
        }

        // For AES, we'd need to add a decryption helper class
        // For now, use XOR as a fallback
        super.encryptString(method, ldc, value, "xor", key, context);
        logger.debug("AES encryption not fully implemented, using XOR for string in method: {}", method.name);
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) &&
               "aes".equalsIgnoreCase(context.getConfig().getStringEncryption().getAlgorithm());
    }
}
