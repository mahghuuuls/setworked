package com.mahghuuuls.setworked.mixin;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParentTooltipPluginTest {
    private static final String OWNER = "com/mahghuuuls/setworks/client/TooltipHandler";
    private static final String EVENT = "(Lnet/minecraftforge/event/entity/player/ItemTooltipEvent;)V";
    private static final String REDIRECT = "redirect$test$setworked$splitTooltip";
    private static final String MARKER = "com/mahghuuuls/setworked/client/ClientHooks$TooltipBridgeInstalled";
    private final ParentTooltipPlugin plugin = new ParentTooltipPlugin();

    @Test
    void declaresCapabilityOnlyWhenTheHandlerCallsTheManagedRedirect() {
        ClassNode target = handler(REDIRECT);
        MethodNode redirect = new MethodNode(0, REDIRECT, "()V", null, null);
        redirect.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,
                "com/mahghuuuls/setworked/client/TooltipCoordinator", "renderUnmanaged", "()V", false));
        target.methods.add(redirect);
        plugin.postApply(OWNER, target, null, null);
        assertTrue(target.interfaces.contains(MARKER));
    }

    @Test
    void rejectsMissingOrUnconnectedRedirects() {
        ClassNode untouched = handler("otherTransform");
        plugin.postApply(OWNER, untouched, null, null);
        assertEquals(0, untouched.interfaces.size());

        ClassNode disconnected = handler(REDIRECT);
        plugin.postApply(OWNER, disconnected, null, null);
        assertEquals(0, disconnected.interfaces.size());
    }

    private static ClassNode handler(String invocation) {
        ClassNode target = new ClassNode();
        target.name = OWNER;
        MethodNode handler = new MethodNode(0, "onTooltip", EVENT, null, null);
        handler.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, OWNER, invocation, "()V", false));
        target.methods.add(handler);
        return target;
    }
}
