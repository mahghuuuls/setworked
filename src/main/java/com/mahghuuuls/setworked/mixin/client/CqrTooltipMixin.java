package com.mahghuuuls.setworked.mixin.client;

import com.mahghuuuls.setworked.client.SourceCapture;
import com.mahghuuuls.setworked.integration.cqr.CqrSource;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Pseudo
@Mixin(targets = {CqrSource.SPIDER_ARMOR, CqrSource.BULL_ARMOR, CqrSource.SLIME_ARMOR, CqrSource.TURTLE_ARMOR},
        remap = false)
public abstract class CqrTooltipMixin {
    @Inject(method = {"func_77624_a", "addInformation"}, at = @At("HEAD"), require = 0)
    private void setworked$startCapture(ItemStack stack, World world, List<String> tooltip, ITooltipFlag flag,
                                      CallbackInfo callback) {
        SourceCapture.begin(stack, tooltip, this, CqrSource.MOD_ID);
    }

    // Tortoiseshell's independent red cooldown is appended before the source checks Shift.
    @Redirect(method = {"func_77624_a", "addInformation"},
            at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"),
            slice = @Slice(from = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Keyboard;isKeyDown(I)Z", ordinal = 0)),
            require = 0)
    private boolean setworked$captureAppend(List<Object> tooltip, Object line) {
        return SourceCapture.append(tooltip, line);
    }
}
