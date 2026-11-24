package com.mahghuuuls.setworked.mixin;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class ParentTooltipPlugin implements IMixinConfigPlugin {
    private static final String TOOLTIP_METHOD = "(Lnet/minecraftforge/event/entity/player/ItemTooltipEvent;)V";
    private static final String COORDINATOR = "com/mahghuuuls/setworked/client/TooltipCoordinator";
    private static final String CAPABILITY = "com/mahghuuuls/setworked/client/ClientHooks$TooltipBridgeInstalled";

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        for (MethodNode method : targetClass.methods) {
            if (!"onTooltip".equals(method.name) || !TOOLTIP_METHOD.equals(method.desc)) {
                continue;
            }

            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (!(instruction instanceof MethodInsnNode)) {
                    continue;
                }
                MethodInsnNode call = (MethodInsnNode) instruction;
                if (targetClass.name.equals(call.owner) && call.name.endsWith("$setworked$splitTooltip")
                        && routesToCoordinator(targetClass, call)) {
                    targetClass.interfaces.add(CAPABILITY);
                    return;
                }
            }
        }
    }

    private static boolean routesToCoordinator(ClassNode target, MethodInsnNode redirect) {
        for (MethodNode method : target.methods) {
            if (!method.name.equals(redirect.name) || !method.desc.equals(redirect.desc)) {
                continue;
            }
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction.getOpcode() == Opcodes.INVOKEVIRTUAL && instruction instanceof MethodInsnNode) {
                    MethodInsnNode call = (MethodInsnNode) instruction;
                    if (COORDINATOR.equals(call.owner) && "renderUnmanaged".equals(call.name)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
