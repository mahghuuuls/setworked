package com.mahghuuuls.setworked.mixin;

import com.mahghuuuls.setworked.integration.cqr.CqrSource;
import com.mahghuuuls.setworked.integration.dungeonadditions.DungeonAdditionsSource;
import com.mahghuuuls.setworked.integration.endexpansion.EndExpansionSource;
import com.mahghuuuls.setworked.integration.mocreatures.ScorpionSet;
import com.mahghuuuls.setworked.integration.stygian.StygianSource;
import com.mahghuuuls.setworked.integration.wizardry.JawmsSource;
import com.mahghuuuls.setworked.integration.wizardry.JewelsSource;
import com.mahghuuuls.setworked.integration.wizardry.WizardrySource;
import net.minecraft.launchwrapper.Launch;
import net.minecraftforge.fml.relauncher.FMLLaunchHandler;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import zone.rong.mixinbooter.ILateMixinLoader;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class TooltipMixins implements ILateMixinLoader {
    public static final String HEI_GRID = "mezz.jei.gui.overlay.IngredientGrid";
    private static final String PARENT = "com.mahghuuuls.setworks.client.TooltipHandler";
    private static final String RENDERER = "com/mahghuuuls/setworks/client/TooltipRenderer";
    private static final String RENDER = "(Lcom/mahghuuuls/setworks/network/DisplaySnapshot;"
            + "Lcom/mahghuuuls/setworks/network/DisplayState;Ljava/util/List;ZL"
            + RENDERER + "$Translator;)Ljava/util/List;";
    private static final String SOURCE_TOOLTIP = "(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;"
            + "Ljava/util/List;Lnet/minecraft/client/util/ITooltipFlag;)V";

    @Override
    public List<String> getMixinConfigs() {
        List<String> configs = new ArrayList<>();
        boolean jewels = sourceSupported(JewelsSource.ITEM_CLASS, 3);
        if (parentEvaluationSupported()) {
            configs.add("mixins.setworked.parent-evaluation.json");
            if (aetherAssignmentSupported()) {
                configs.add("mixins.setworked.aether-candidates.json");
            }
        }
        if (!FMLLaunchHandler.side().isClient()) {
            return configs;
        }
        if (parentSupported()) {
            configs.add("mixins.setworked.parent.json");
            configs.add("mixins.setworked.chest.json");
            if (heiHoverSupported()) {
                configs.add("mixins.setworked.hei-chest.json");
            }
            if (sourceSupported(ScorpionSet.ARMOR_CLASS, 10)) {
                configs.add("mixins.setworked.mocreatures.json");
            }
            if (sourceSupported(WizardrySource.ARMOR_CLASS, 5)) {
                configs.add("mixins.setworked.wizardry.json");
                if (jawmsSupported()) {
                    configs.add("mixins.setworked.jawms.json");
                }
            }
            if (sourceSupported(CqrSource.SPIDER_ARMOR, 2) && sourceSupported(CqrSource.BULL_ARMOR, 2)
                    && sourceSupported(CqrSource.SLIME_ARMOR, 2) && sourceSupported(CqrSource.TURTLE_ARMOR, 3)) {
                configs.add("mixins.setworked.cqr.json");
            }
            if (sourceSupported(EndExpansionSource.ARMOR_BASE, 2)
                    && sourceSupported(EndExpansionSource.LAMENTED_HELMET, 2)
                    && sourceSupported(EndExpansionSource.LAMENTED_CHESTPLATE, 2)) {
                configs.add("mixins.setworked.end-expansion.json");
            }
            if (sourceSupported(DungeonAdditionsSource.FLAME_ARMOR, 2)
                    && sourceSupported(DungeonAdditionsSource.DRAUGR_HELMET, 2)
                    && sourceSupported(DungeonAdditionsSource.DRAUGR_CHESTPLATE, 2)) {
                configs.add("mixins.setworked.dungeon-additions.json");
            }
            if (sourceSupported(StygianSource.CHESTPLATE, 1) && sourceSupported(StygianSource.LEGGINGS, 1)) {
                configs.add("mixins.setworked.stygian.json");
            }
            if (jewels
                    && hasCallShape(JewelsSource.ITEM_CLASS, "func_77624_a", "addInformation", SOURCE_TOOLTIP,
                    Opcodes.INVOKEINTERFACE, "java/util/List", "size", "()I", 1)) {
                configs.add("mixins.setworked.jewels.json");
            }
        }
        return configs;
    }

    private static boolean parentEvaluationSupported() {
        String base = "com/mahghuuuls/setworks/core/";
        String scan = "(Lnet/minecraft/entity/player/EntityPlayer;)Ljava/util/Set;";
        String evaluate = "(L" + base + "eval/PlayerSetState;L" + base
                + "eval/EvaluationInput;)L" + base + "eval/Evaluator$Result;";
        return hasCallShape(ParentEvaluationPlugin.TRACKER, "onPlayerTick", null,
                "(Lnet/minecraftforge/fml/common/gameevent/TickEvent$PlayerTickEvent;)V",
                Opcodes.INVOKEVIRTUAL, base + "location/LocationView", "scan", scan, 1)
                && hasCallShape(ParentEvaluationPlugin.EVALUATOR, "evaluate", null, evaluate,
                Opcodes.INVOKEVIRTUAL, base + "match/CompiledDefinitions", "sets", "()Ljava/util/Collection;", 3)
                && hasCallShape(ParentEvaluationPlugin.EVALUATOR, "evaluate", null, evaluate, Opcodes.INVOKEVIRTUAL,
                base + "match/CompiledDefinitions", "setsReferencing", "(Ljava/lang/String;)Ljava/util/List;", 1);
    }

    private static boolean aetherAssignmentSupported() {
        String base = "com/mahghuuuls/setworks/core/";
        return hasCallShape(ParentEvaluationPlugin.EVALUATOR, "evaluate", null,
                "(L" + base + "eval/PlayerSetState;L" + base + "eval/EvaluationInput;)L" + base + "eval/Evaluator$Result;",
                Opcodes.INVOKESTATIC, base + "match/PieceAssignment", "assign",
                "(L" + base + "match/CompiledSet;Ljava/util/List;)Ljava/util/Map;", 1);
    }

    public static boolean parentSupported() {
        return hasCallShape(PARENT, "onTooltip", null,
                "(Lnet/minecraftforge/event/entity/player/ItemTooltipEvent;)V",
                Opcodes.INVOKESTATIC, RENDERER, "render", RENDER, 1);
    }

    private static boolean sourceSupported(String owner, int appends) {
        return hasCallShape(owner, "func_77624_a", "addInformation", SOURCE_TOOLTIP,
                Opcodes.INVOKEINTERFACE, "java/util/List", "add", "(Ljava/lang/Object;)Z", appends);
    }

    private static boolean heiHoverSupported() {
        String arguments = "(Lnet/minecraft/client/Minecraft;II";
        String renderer = "mezz/jei/render/IngredientRenderer";
        return hasCallShape(HEI_GRID, "drawTooltips", null, arguments + ")V",
                Opcodes.INVOKEVIRTUAL, renderer, "drawTooltip", arguments + ")V", 1)
                && hasCallShape(HEI_GRID, "drawTooltips", null, arguments + ")V",
                Opcodes.INVOKEVIRTUAL, renderer, "drawTooltip", arguments + "Ljava/util/List;)V", 1);
    }

    private static boolean jawmsSupported() {
        String message = "Lnet/minecraftforge/fml/common/network/simpleimpl/IMessage;";
        String context = "Lnet/minecraftforge/fml/common/network/simpleimpl/MessageContext;";
        String typed = "L" + JawmsSource.RULES_MESSAGE.replace('.', '/') + ";";
        return hasCallShape(JawmsSource.RULES_HANDLER, "onMessage", null, "(" + message + context + ")" + message,
                Opcodes.INVOKEVIRTUAL, JawmsSource.RULES_HANDLER.replace('.', '/'), "onMessage",
                "(" + typed + context + ")" + message, 1)
                && hasCallShape(JawmsSource.TOOLTIP_HANDLER, "tooltip", null,
                "(Lnet/minecraftforge/event/entity/player/ItemTooltipEvent;)V", Opcodes.INVOKESTATIC,
                JawmsSource.TOOLTIP_HANDLER.replace('.', '/'), "insertAfter",
                "(Ljava/util/List;Ljava/lang/String;Ljava/lang/String;)V", 1);
    }

    private static boolean hasCallShape(String owner, String methodName, String alternateName, String descriptor,
                                        int opcode, String callee, String call, String callDescriptor, int expected) {
        try {
            byte[] bytes = Launch.classLoader.getClassBytes(owner);
            if (bytes == null) {
                return false;
            }
            ClassNode node = new ClassNode();
            new ClassReader(bytes).accept(node, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            int count = 0;
            for (MethodNode method : node.methods) {
                if ((!methodName.equals(method.name) && !method.name.equals(alternateName))
                        || !descriptor.equals(method.desc)) {
                    continue;
                }
                for (AbstractInsnNode instruction : method.instructions.toArray()) {
                    if (instruction.getOpcode() == opcode && instruction instanceof MethodInsnNode) {
                        MethodInsnNode invoked = (MethodInsnNode) instruction;
                        if (callee.equals(invoked.owner) && call.equals(invoked.name)
                                && callDescriptor.equals(invoked.desc)) {
                            count++;
                        }
                    }
                }
            }
            return count == expected;
        } catch (IOException | RuntimeException failure) {
            return false;
        }
    }
}
