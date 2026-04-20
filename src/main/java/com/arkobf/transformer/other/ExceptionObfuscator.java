package com.arkobf.transformer.other;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.Random;

public class ExceptionObfuscator extends AbstractTransformer {
    private final Random random;

    public ExceptionObfuscator() {
        super("exception_obfuscation", 161);
        this.random = new Random();
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (shouldSkipClass(classNode, context)) {
            return;
        }

        for (MethodNode method : classNode.methods) {
            if (method.instructions.size() > 20 && method.tryCatchBlocks == null) {
                insertRedundantTryCatch(method, context);
            }
        }
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context);
    }

    private void insertRedundantTryCatch(MethodNode method, ObfuscationContext context) {
        InsnList instructions = method.instructions;
        int tryCatchCount = Math.min(2, instructions.size() / 30);

        for (int i = 0; i < tryCatchCount; i++) {
            AbstractInsnNode start = findTryCatchStart(instructions);
            if (start == null) {
                continue;
            }

            AbstractInsnNode end = findTryCatchEnd(start, instructions);
            if (end == null) {
                continue;
            }

            LabelNode handler = new LabelNode();
            LabelNode afterHandler = new LabelNode();

            // Create try-catch block that never catches anything
            TryCatchBlockNode tryCatch = new TryCatchBlockNode(
                (LabelNode) start,
                (LabelNode) end,
                handler,
                "java/lang/RuntimeException"
            );

            // Add handler that just rethrows
            InsnList handlerInstructions = new InsnList();
            handlerInstructions.add(new InsnNode(Opcodes.ATHROW));
            handlerInstructions.add(afterHandler);

            method.tryCatchBlocks.add(tryCatch);
            method.instructions.insert(end, afterHandler);
            method.instructions.insert(afterHandler, handlerInstructions);
            method.instructions.insert(handlerInstructions, handler);

            context.getStatistics().addControlFlowsModified(1);
            logger.debug("Inserted redundant try-catch in method: {}", method.name);
        }
    }

    private AbstractInsnNode findTryCatchStart(InsnList instructions) {
        java.util.List<AbstractInsnNode> candidates = new java.util.ArrayList<>();

        for (AbstractInsnNode insn = instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn.getType() == AbstractInsnNode.LABEL) {
                candidates.add(insn);
            }
        }

        if (candidates.isEmpty()) {
            return null;
        }

        return candidates.get(random.nextInt(candidates.size()));
    }

    private AbstractInsnNode findTryCatchEnd(AbstractInsnNode start, InsnList instructions) {
        int instructionsToCover = 10;
        AbstractInsnNode current = start;

        for (int i = 0; i < instructionsToCover && current != null; i++) {
            current = current.getNext();
        }

        return current;
    }
}
