package com.mahghuuuls.setworked.mixin.client;

import com.mahghuuuls.setworked.client.ChestHover;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Pseudo
@Mixin(targets = "mezz.jei.plugins.vanilla.ingredients.item.ItemStackRenderer", remap = false)
public abstract class HeiItemTooltipMixin {
    @Redirect(method = "getTooltip(Lnet/minecraft/client/Minecraft;Lnet/minecraft/item/ItemStack;"
            + "Lnet/minecraft/client/util/ITooltipFlag;)Ljava/util/List;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;func_82840_a("
                    + "Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/client/util/ITooltipFlag;)Ljava/util/List;"),
            require = 0)
    private List<String> setworked$formatIngredient(ItemStack stack, EntityPlayer viewer, ITooltipFlag flag) {
        return ChestHover.format(stack, () -> stack.getTooltip(viewer, flag));
    }
}
