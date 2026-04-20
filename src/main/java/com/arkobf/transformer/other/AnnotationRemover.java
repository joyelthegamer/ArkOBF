package com.arkobf.transformer.other;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.FieldNode;

import java.util.List;

public class AnnotationRemover extends AbstractTransformer {

    public AnnotationRemover() {
        super("annotation_remover", 30);
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (shouldSkipClass(classNode, context)) {
            return;
        }

        removeClassAnnotations(classNode);
        removeMethodAnnotations(classNode);
        removeFieldAnnotations(classNode);
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context);
    }

    private void removeClassAnnotations(ClassNode classNode) {
        if (classNode.visibleAnnotations != null) {
            List<AnnotationNode> toRemove = new java.util.ArrayList<>();
            for (AnnotationNode annotation : classNode.visibleAnnotations) {
                if (canRemoveAnnotation(annotation.desc)) {
                    toRemove.add(annotation);
                }
            }
            classNode.visibleAnnotations.removeAll(toRemove);
        }

        if (classNode.invisibleAnnotations != null) {
            List<AnnotationNode> toRemove = new java.util.ArrayList<>();
            for (AnnotationNode annotation : classNode.invisibleAnnotations) {
                if (canRemoveAnnotation(annotation.desc)) {
                    toRemove.add(annotation);
                }
            }
            classNode.invisibleAnnotations.removeAll(toRemove);
        }
    }

    private void removeMethodAnnotations(ClassNode classNode) {
        for (MethodNode method : classNode.methods) {
            if (method.visibleAnnotations != null) {
                List<AnnotationNode> toRemove = new java.util.ArrayList<>();
                for (AnnotationNode annotation : method.visibleAnnotations) {
                    if (canRemoveAnnotation(annotation.desc)) {
                        toRemove.add(annotation);
                    }
                }
                method.visibleAnnotations.removeAll(toRemove);
            }

            if (method.invisibleAnnotations != null) {
                List<AnnotationNode> toRemove = new java.util.ArrayList<>();
                for (AnnotationNode annotation : method.invisibleAnnotations) {
                    if (canRemoveAnnotation(annotation.desc)) {
                        toRemove.add(annotation);
                    }
                }
                method.invisibleAnnotations.removeAll(toRemove);
            }
        }
    }

    private void removeFieldAnnotations(ClassNode classNode) {
        for (FieldNode field : classNode.fields) {
            if (field.visibleAnnotations != null) {
                List<AnnotationNode> toRemove = new java.util.ArrayList<>();
                for (AnnotationNode annotation : field.visibleAnnotations) {
                    if (canRemoveAnnotation(annotation.desc)) {
                        toRemove.add(annotation);
                    }
                }
                field.visibleAnnotations.removeAll(toRemove);
            }

            if (field.invisibleAnnotations != null) {
                List<AnnotationNode> toRemove = new java.util.ArrayList<>();
                for (AnnotationNode annotation : field.invisibleAnnotations) {
                    if (canRemoveAnnotation(annotation.desc)) {
                        toRemove.add(annotation);
                    }
                }
                field.invisibleAnnotations.removeAll(toRemove);
            }
        }
    }

    private boolean canRemoveAnnotation(String desc) {
        // Keep runtime annotations that frameworks might need
        String[] keepPatterns = {
            "Lorg/springframework/",
            "Ljavax/",
            "Ljakarta/",
            "Lcom/google/",
            "Lcom/fasterxml/",
            "Lcom/jakarta/"
        };

        for (String pattern : keepPatterns) {
            if (desc.startsWith(pattern)) {
                return false;
            }
        }

        // Remove debug and other non-essential annotations
        return true;
    }
}
