package com.arkobf.transformer.name;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

public abstract class AbstractNameObfuscator extends AbstractTransformer {
    protected final NameGenerator nameGenerator;

    protected AbstractNameObfuscator(String name, int priority) {
        super(name, priority);
        this.nameGenerator = new NameGenerator();
    }

    protected String generateClassName(ObfuscationContext context) {
        return nameGenerator.generateClassName();
    }

    protected String generateMethodName(ObfuscationContext context) {
        return nameGenerator.generateMethodName();
    }

    protected String generateFieldName(ObfuscationContext context) {
        return nameGenerator.generateFieldName();
    }

    protected boolean shouldRenameMethod(MethodNode method, ObfuscationContext context) {
        // Skip excluded methods
        if (context.isMethodExcluded(method.name)) {
            return false;
        }

        // Skip constructors
        if (method.name.equals("<init>") || method.name.equals("<clinit>")) {
            return false;
        }

        // Skip main method
        if (method.name.equals("main") && method.desc.equals("([Ljava/lang/String;)V")) {
            return false;
        }

        // Skip common Object methods
        if (method.name.equals("toString") || method.name.equals("equals") || 
            method.name.equals("hashCode") || method.name.equals("clone")) {
            return false;
        }

        return true;
    }
}
