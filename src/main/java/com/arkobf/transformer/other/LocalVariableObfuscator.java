package com.arkobf.transformer.other;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LocalVariableNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.Collections;
import java.util.List;

public class LocalVariableObfuscator extends AbstractTransformer {

    public LocalVariableObfuscator() {
        super("local_variable_obfuscation", 160);
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (shouldSkipClass(classNode, context)) {
            return;
        }

        for (MethodNode method : classNode.methods) {
            obfuscateLocalVariables(method, context);
        }
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context);
    }

    private void obfuscateLocalVariables(MethodNode method, ObfuscationContext context) {
        if (method.localVariables == null) {
            return;
        }

        List<LocalVariableNode> localVariables = method.localVariables;

        // Skip 'this' parameter and parameters
        int startIndex = ((method.access & org.objectweb.asm.Opcodes.ACC_STATIC) != 0) ? 0 : 1;
        if (method.desc.contains("(")) {
            // Count parameters
            String params = method.desc.substring(1, method.desc.indexOf(')'));
            for (int i = 0; i < params.length(); i++) {
                char c = params.charAt(i);
                if (c == 'L') {
                    while (i < params.length() && params.charAt(i) != ';') {
                        i++;
                    }
                } else if (c == 'J' || c == 'D') {
                    startIndex++;
                }
                startIndex++;
            }
        }

        for (int i = startIndex; i < localVariables.size(); i++) {
            LocalVariableNode lv = localVariables.get(i);
            if (lv != null && !lv.name.startsWith("this")) {
                lv.name = "v" + i;
                logger.debug("Obfuscated local variable {} in method: {}", lv.name, method.name);
            }
        }
    }
}
