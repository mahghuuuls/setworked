package com.mahghuuuls.setworked.mixin.client;

import com.mahghuuuls.setworked.client.SourceCapture;
import com.mahghuuuls.setworked.integration.wizardry.JewelsSource;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Pseudo
@Mixin(targets = JewelsSource.ITEM_CLASS, remap = false)
public abstract class JewelsTooltipMixin {
    @Redirect(method = {"func_77624_a", "addInformation"},
            at = @At(value = "INVOKE", target = "Ljava/util/List;size()I"), require = 0)
    private int setworked$captureCount(List<?> active, ItemStack stack, World world, List<String> tooltip,
                                        ITooltipFlag flag) {
        int count = active.size();
        int expectedLines = count < JewelsSource.SET.activationThreshold() ? 1 : 2 + (flag.isAdvanced() ? count : 0);
        SourceCapture.beginJewels(stack, tooltip, this, JewelsSource.MOD_ID, count, expectedLines);
        return count;
    }

    @Redirect(method = {"func_77624_a", "addInformation"},
            at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"), require = 0)
    private boolean setworked$captureLine(List<Object> tooltip, Object line) {
        return SourceCapture.append(tooltip, line);
    }
}
