package com.arkobf.transformer.resource;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.tree.ClassNode;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ResourceRenamer extends AbstractTransformer {
    private static final Map<String, String> resourceMap = new HashMap<>();

    public ResourceRenamer() {
        super("resource_renamer", 191);
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (context.getConfig().getResourceObfuscation() == null ||
            !context.getConfig().getResourceObfuscation().isRenameFiles()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        logger.debug("Resource renaming enabled for class: {}", classNode.name);
        // Resource renaming is handled during JAR processing
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) &&
               context.getConfig().getResourceObfuscation() != null &&
               context.getConfig().getResourceObfuscation().isRenameFiles();
    }

    public static String generateObfuscatedName(String originalName) {
        if (resourceMap.containsKey(originalName)) {
            return resourceMap.get(originalName);
        }

        // Extract file extension
        int dotIndex = originalName.lastIndexOf('.');
        String extension = dotIndex > 0 ? originalName.substring(dotIndex) : "";
        String obfuscatedName = generateRandomName() + extension;

        resourceMap.put(originalName, obfuscatedName);
        return obfuscatedName;
    }

    private static String generateRandomName() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    public static Map<String, String> getResourceMap() {
        return new HashMap<>(resourceMap);
    }

    public static void clearResourceMap() {
        resourceMap.clear();
    }
}
