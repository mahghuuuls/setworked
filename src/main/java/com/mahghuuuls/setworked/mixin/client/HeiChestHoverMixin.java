package com.mahghuuuls.setworked.mixin.client;

import com.mahghuuuls.setworked.client.ItemHover;
import com.mahghuuuls.setworked.client.HeiHoverSource;
import com.mahghuuuls.setworked.mixin.TooltipMixins;
import mezz.jei.render.IngredientRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Pseudo
@Mixin(targets = TooltipMixins.HEI_GRID, remap = false)
public abstract class HeiChestHoverMixin {
    @Redirect(method = "drawTooltips", at = @At(value = "INVOKE",
            target = "Lmezz/jei/render/IngredientRenderer;drawTooltip(Lnet/minecraft/client/Minecraft;II)V"),
            require = 0)
    private void setworked$drawIngredient(IngredientRenderer<?> renderer, Minecraft minecraft, int x, int y) {
        if (ItemHover.isSupportedScreen(minecraft.currentScreen) && HeiHoverSource.isQualified()) {
            setworked$drawScoped(renderer, minecraft, () -> renderer.drawTooltip(minecraft, x, y));
        } else {
            renderer.drawTooltip(minecraft, x, y);
        }
    }

    @Redirect(method = "drawTooltips", at = @At(value = "INVOKE",
            target = "Lmezz/jei/render/IngredientRenderer;drawTooltip(Lnet/minecraft/client/Minecraft;IILjava/util/List;)V"),
            require = 0)
    private void setworked$drawIngredientWithExtraLines(IngredientRenderer<?> renderer, Minecraft minecraft,
                                                       int x, int y, List<String> extraLines) {
        if (ItemHover.isSupportedScreen(minecraft.currentScreen) && HeiHoverSource.isQualified()) {
            setworked$drawScoped(renderer, minecraft, () -> renderer.drawTooltip(minecraft, x, y, extraLines));
        } else {
            renderer.drawTooltip(minecraft, x, y, extraLines);
        }
    }

    @Unique
    private static void setworked$drawScoped(IngredientRenderer<?> renderer, Minecraft minecraft, Runnable draw) {
        Object ingredient = renderer.getElement().getIngredient();
        if (ingredient instanceof ItemStack) {
            ItemHover.draw(minecraft.currentScreen, (ItemStack) ingredient, draw);
        } else {
            draw.run();
        }
    }
}
