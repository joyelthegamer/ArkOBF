package com.arkobf.transformer.name;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ClassNameObfuscator extends AbstractTransformer {
    private static final Logger logger = LoggerFactory.getLogger(ClassNameObfuscator.class);
    private final NameGenerator nameGenerator;

    public ClassNameObfuscator() {
        super("class_name_obfuscation", 100);
        this.nameGenerator = new NameGenerator();
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (!context.getConfig().getNameObfuscation().isClasses()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        String oldName = classNode.name;
        String newName = nameGenerator.generateClassName();

        context.getClassNameMap().put(oldName, newName);
        classNode.name = newName;

        context.getStatistics().incrementClassesProcessed();
        logger.debug("Renamed class: {} -> {}", oldName, newName);
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) && 
               context.getConfig().getNameObfuscation() != null &&
               context.getConfig().getNameObfuscation().isClasses();
    }
}
