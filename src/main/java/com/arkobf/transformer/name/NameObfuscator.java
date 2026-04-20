package com.arkobf.transformer.name;

import com.arkobf.core.ObfuscationContext;
import org.objectweb.asm.tree.ClassNode;

public class NameObfuscator extends AbstractNameObfuscator {
    public NameObfuscator() {
        super("name_obfuscation", 100);
    }

    @Override
    protected void obfuscateClass(ClassNode classNode, ObfuscationContext context) {
        if (!context.getConfig().getNameObfuscation().isClasses()) {
            return;
        }

        String oldName = classNode.name;
        if (!shouldRename(classNode, context)) {
            return;
        }

        String newName = generateClassName(context);
        context.getClassNameMap().put(oldName, newName);
        classNode.name = newName;

        logger.debug("Renamed class: {} -> {}", oldName, newName);
    }

    private boolean shouldRename(ClassNode classNode, ObfuscationContext context) {
        String className = classNode.name.replace('/', '.');
        
        // Skip excluded classes
        if (context.isClassExcluded(className)) {
            return false;
        }

        // Skip main class if preserve_main is enabled
        if (context.getConfig().getNameObfuscation().isPreserveMain()) {
            for (var method : classNode.methods) {
                if (method.name.equals("main") && method.desc.equals("([Ljava/lang/String;)V")) {
                    return false;
                }
            }
        }

        // Skip Serializable classes if preserve_serial is enabled
        if (context.getConfig().getNameObfuscation().isPreserveSerial()) {
            if (classNode.interfaces != null) {
                for (String iface : classNode.interfaces) {
                    if (iface.equals("java/io/Serializable")) {
                        return false;
                    }
                }
            }
        }

        return true;
    }
}
