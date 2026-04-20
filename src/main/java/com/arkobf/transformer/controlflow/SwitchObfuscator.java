package com.arkobf.transformer.controlflow;

import com.arkobf.core.ObfuscationContext;
import com.arkobf.transformer.AbstractTransformer;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.*;

public class SwitchObfuscator extends AbstractTransformer {

    public SwitchObfuscator() {
        super("switch_obfuscator", 203);
    }

    @Override
    public void transform(ClassNode classNode, ObfuscationContext context) {
        if (!context.getConfig().getControlFlowObfuscation().isSwitchObfuscation()) {
            return;
        }

        if (shouldSkipClass(classNode, context)) {
            return;
        }

        for (MethodNode method : classNode.methods) {
            transformSwitches(method, context);
        }
    }

    @Override
    public boolean isEnabled(ObfuscationContext context) {
        return super.isEnabled(context) && 
               context.getConfig().getControlFlowObfuscation() != null &&
               context.getConfig().getControlFlowObfuscation().isSwitchObfuscation();
    }

    private void transformSwitches(MethodNode method, ObfuscationContext context) {
        InsnList instructions = method.instructions;

        for (AbstractInsnNode insn = instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn.getType() == AbstractInsnNode.LOOKUPSWITCH_INSN) {
                LookupSwitchInsnNode switchInsn = (LookupSwitchInsnNode) insn;
                transformLookupSwitch(method, switchInsn, context);
                context.getStatistics().addControlFlowsModified(1);
            } else if (insn.getType() == AbstractInsnNode.TABLESWITCH_INSN) {
                TableSwitchInsnNode switchInsn = (TableSwitchInsnNode) insn;
                transformTableSwitch(method, switchInsn, context);
                context.getStatistics().addControlFlowsModified(1);
            }
        }
    }

    private void transformLookupSwitch(MethodNode method, LookupSwitchInsnNode switchInsn, ObfuscationContext context) {
        // Transform switch into nested if-else chains
        List<Integer> keys = new ArrayList<>(switchInsn.keys);
        List<LabelNode> labels = new ArrayList<>(switchInsn.labels);

        InsnList ifElseChain = new InsnList();
        LabelNode endLabel = new LabelNode();

        // Create if-else chain
        for (int i = 0; i < keys.size(); i++) {
            int key = keys.get(i);
            LabelNode targetLabel = labels.get(i);

            ifElseChain.add(new InsnNode(Opcodes.DUP));
            ifElseChain.add(new IntInsnNode(Opcodes.BIPUSH, key));
            LabelNode nextCheck = (i < keys.size() - 1) ? new LabelNode() : endLabel;
            ifElseChain.add(new JumpInsnNode(Opcodes.IF_ICMPNE, nextCheck));
            ifElseChain.add(new InsnNode(Opcodes.POP));
            ifElseChain.add(new JumpInsnNode(Opcodes.GOTO, targetLabel));
            ifElseChain.add(nextCheck);
        }

        // Default case
        ifElseChain.add(new InsnNode(Opcodes.POP));
        ifElseChain.add(new JumpInsnNode(Opcodes.GOTO, switchInsn.dflt));
        ifElseChain.add(endLabel);

        // Replace switch with if-else chain
        method.instructions.insert(switchInsn, ifElseChain);
        method.instructions.remove(switchInsn);

        logger.debug("Transformed lookup switch in method: {}", method.name);
    }

    private void transformTableSwitch(MethodNode method, TableSwitchInsnNode switchInsn, ObfuscationContext context) {
        // Transform table switch into lookup switch first, then to if-else
        InsnList ifElseChain = new InsnList();
        LabelNode endLabel = new LabelNode();

        for (int i = 0; i < switchInsn.labels.size(); i++) {
            int key = switchInsn.min + i;
            LabelNode targetLabel = switchInsn.labels.get(i);

            ifElseChain.add(new InsnNode(Opcodes.DUP));
            ifElseChain.add(new IntInsnNode(Opcodes.BIPUSH, key));
            LabelNode nextCheck = (i < switchInsn.labels.size() - 1) ? new LabelNode() : endLabel;
            ifElseChain.add(new JumpInsnNode(Opcodes.IF_ICMPNE, nextCheck));
            ifElseChain.add(new InsnNode(Opcodes.POP));
            ifElseChain.add(new JumpInsnNode(Opcodes.GOTO, targetLabel));
            ifElseChain.add(nextCheck);
        }

        // Default case
        ifElseChain.add(new InsnNode(Opcodes.POP));
        ifElseChain.add(new JumpInsnNode(Opcodes.GOTO, switchInsn.dflt));
        ifElseChain.add(endLabel);

        // Replace switch with if-else chain
        method.instructions.insert(switchInsn, ifElseChain);
        method.instructions.remove(switchInsn);

        logger.debug("Transformed table switch in method: {}", method.name);
    }
}
