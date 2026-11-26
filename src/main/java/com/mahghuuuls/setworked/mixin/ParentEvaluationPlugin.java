package com.mahghuuuls.setworked.mixin;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class ParentEvaluationPlugin implements IMixinConfigPlugin {
    static final String TRACKER = "com.mahghuuuls.setworks.core.eval.PlayerStateTracker";
    static final String EVALUATOR = "com.mahghuuuls.setworks.core.eval.Evaluator";
    private static final String BRIDGE = "com/mahghuuuls/setworked/compat/setworks/ParentEvaluation$";

    @Override
    public void postApply(String targetName, ClassNode target, String mixinName, IMixinInfo mixinInfo) {
        if (TRACKER.equals(targetName) && calls(target, "onPlayerTick", "scan") == 1
                && calls(target, "rebuildEvaluate", "scan") == 1
                && calls(target, "onPlayerTick", "finishTick") > 0
                && calls(target, "rebuildEvaluate", "finishRebuild") > 0) {
            mark(target, "ScanHookInstalled");
        }
        if (EVALUATOR.equals(targetName) && calls(target, "evaluate", "availableSets") == 3
                && calls(target, "evaluate", "changedSets") == 1) {
            mark(target, "EvaluationHookInstalled");
        }
        if (EVALUATOR.equals(targetName) && calls(target, "evaluate", "assignAetherCandidates") == 1) {
            mark(target, "AetherCandidateHookInstalled");
        }
    }

    private static void mark(ClassNode target, String role) {
        String marker = BRIDGE + role;
        if (!target.interfaces.contains(marker)) {
            target.interfaces.add(marker);
        }
    }

    private static int calls(ClassNode target, String methodName, String callback) {
        int count = 0;
        for (MethodNode method : target.methods) {
            if (!methodName.equals(method.name)) {
                continue;
            }
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction instanceof MethodInsnNode) {
                    MethodInsnNode call = (MethodInsnNode) instruction;
                    if (target.name.equals(call.owner) && call.name.endsWith("$setworked$" + callback)) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String target, String mixin) { return true; }
    @Override public void acceptTargets(Set<String> targets, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String name, ClassNode target, String mixin, IMixinInfo info) {}
}
