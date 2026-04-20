package com.arkobf.transformer.name;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class MethodNameObfuscator extends AbstractTransformer {
    private static final Logger logger = LoggerFactory.getLogger(MethodNameObfuscator.class);
    private final NameGenerator nameGenerator;

    public MethodNameObfuscator() {
        super("method_name_obfuscation", 101);
        this.nameGenerator = new NameGenerator();
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (!context.getConfig().getNameObfuscation().isMethods()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        List<MethodNode> methods = classNode.methods;
        int obfuscatedCount = 0;

        for (MethodNode method : methods) {
            if (shouldRenameMethod(method, context)) {
                String oldName = method.name;
                String newName = nameGenerator.generateMethodName();
                
                String key = classNode.name + "." + oldName + method.desc;
                context.getMethodNameMap().put(key, newName);
                
                method.name = newName;
                obfuscatedCount++;
                
                logger.debug("Renamed method: {}.{} -> {}", classNode.name, oldName, newName);
            }
        }

        context.getStatistics().addMethodsObfuscated(obfuscatedCount);
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) && 
               context.getConfig().getNameObfuscation() != null &&
               context.getConfig().getNameObfuscation().isMethods();
    }

    private boolean shouldRenameMethod(MethodNode method, ObfuscationContext context) {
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

        // Skip native methods
        if ((method.access & org.objectweb.asm.Opcodes.ACC_NATIVE) != 0) {
            return false;
        }

        return true;
    }
}
