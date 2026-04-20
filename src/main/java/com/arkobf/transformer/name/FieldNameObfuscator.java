package com.arkobf.transformer.name;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class FieldNameObfuscator extends AbstractTransformer {
    private static final Logger logger = LoggerFactory.getLogger(FieldNameObfuscator.class);
    private final NameGenerator nameGenerator;

    public FieldNameObfuscator() {
        super("field_name_obfuscation", 102);
        this.nameGenerator = new NameGenerator();
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (!context.getConfig().getNameObfuscation().isFields()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        List<FieldNode> fields = classNode.fields;
        int obfuscatedCount = 0;

        for (FieldNode field : fields) {
            if (shouldRenameField(field, context)) {
                String oldName = field.name;
                String newName = nameGenerator.generateFieldName();
                
                String key = classNode.name + "." + oldName;
                context.getFieldNameMap().put(key, newName);
                
                field.name = newName;
                obfuscatedCount++;
                
                logger.debug("Renamed field: {}.{} -> {}", classNode.name, oldName, newName);
            }
        }

        context.getStatistics().addFieldsObfuscated(obfuscatedCount);
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) && 
               context.getConfig().getNameObfuscation() != null &&
               context.getConfig().getNameObfuscation().isFields();
    }

    private boolean shouldRenameField(FieldNode field, ObfuscationContext context) {
        // Skip constants (final static fields)
        if ((field.access & org.objectweb.asm.Opcodes.ACC_FINAL) != 0 &&
            (field.access & org.objectweb.asm.Opcodes.ACC_STATIC) != 0) {
            return false;
        }

        // Skip serialized fields
        if (field.name.equals("serialVersionUID")) {
            return false;
        }

        return true;
    }
}
