package com.arkobf.transformer.controlflow;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.List;
import java.util.Random;

public class OpaquePredicateInserter extends AbstractTransformer {
    private final Random random;

    public OpaquePredicateInserter() {
        super("opaque_predicate_inserter", 200);
        this.random = new Random();
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (!context.getConfig().getControlFlowObfuscation().isOpaquePredicates()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        for (MethodNode method : classNode.methods) {
            if (method.instructions.size() > 10) {
                insertOpaquePredicates(method, context);
            }
        }
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) && 
               context.getConfig().getControlFlowObfuscation() != null &&
               context.getConfig().getControlFlowObfuscation().isOpaquePredicates();
    }

    private void insertOpaquePredicates(MethodNode method, ObfuscationContext context) {
        InsnList instructions = method.instructions;
        int predicateCount = Math.min(3, instructions.size() / 20);

        for (int i = 0; i < predicateCount; i++) {
            AbstractInsnNode target = findInsertionPoint(instructions);
            if (target != null) {
                insertOpaquePredicate(method, target, context);
                context.getStatistics().addControlFlowsModified(1);
            }
        }
    }

    private AbstractInsnNode findInsertionPoint(InsnList instructions) {
        List<AbstractInsnNode> candidates = new java.util.ArrayList<>();
        
        for (AbstractInsnNode insn = instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (isSafeInsertionPoint(insn)) {
                candidates.add(insn);
            }
        }
        
        if (candidates.isEmpty()) {
            return null;
        }
        
        return candidates.get(random.nextInt(candidates.size()));
    }

    private boolean isSafeInsertionPoint(AbstractInsnNode insn) {
        // Don't insert before control transfer instructions
        if (insn.getType() == AbstractInsnNode.JUMP_INSN || 
            insn.getType() == AbstractInsnNode.LABEL) {
            return false;
        }
        
        // Don't insert before return instructions
        if (insn.getOpcode() == Opcodes.RETURN || 
            insn.getOpcode() == Opcodes.IRETURN ||
            insn.getOpcode() == Opcodes.ARETURN ||
            insn.getOpcode() == Opcodes.LRETURN ||
            insn.getOpcode() == Opcodes.DRETURN ||
            insn.getOpcode() == Opcodes.FRETURN) {
            return false;
        }
        
        return true;
    }

    private void insertOpaquePredicate(MethodNode method, AbstractInsnNode target, ObfuscationContext context) {
        InsnList predicate = new InsnList();
        
        // Create a simple opaque predicate: (x * 2) / 2 == x (always true)
        // But disguised: ((x & 1) | 1) == 1 (always true when x is odd, but we control x)
        predicate.add(new IntInsnNode(Opcodes.BIPUSH, 7));
        predicate.add(new InsnNode(Opcodes.ICONST_1));
        predicate.add(new InsnNode(Opcodes.IAND));
        predicate.add(new InsnNode(Opcodes.ICONST_1));
        predicate.add(new InsnNode(Opcodes.IOR));
        predicate.add(new InsnNode(Opcodes.ICONST_1));
        LabelNode continueLabel = new LabelNode();
        predicate.add(new JumpInsnNode(Opcodes.IF_ICMPNE, continueLabel));
        predicate.add(new InsnNode(Opcodes.NOP));
        predicate.add(continueLabel);
        
        method.instructions.insertBefore(target, predicate);
        logger.debug("Inserted opaque predicate in method: {}", method.name);
    }
}
