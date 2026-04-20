package com.arkobf.transformer;

import com.arkobf.core.ObfuscationContext;
import org.objectweb.asm.tree.ClassNode;

public interface Transformer {
    /**
     * Transform the given class node
     * @param classNode The class to transform
     * @param context The obfuscation context
     */
    void transform(ClassNode classNode, ObfuscationContext context);

    /**
     * Get the name of this transformer
     * @return The transformer name
     */
    String getName();

    /**
     * Get the priority of this transformer (lower values execute first)
     * @return The priority value
     */
    int getPriority();

    /**
     * Check if this transformer is enabled in the given context
     * @param context The obfuscation context
     * @return true if enabled, false otherwise
     */
    boolean isEnabled(ObfuscationContext context);
}
