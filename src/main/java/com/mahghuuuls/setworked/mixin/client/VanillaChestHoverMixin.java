package com.mahghuuuls.setworked.mixin.client;

import com.mahghuuuls.setworked.client.ItemHover;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(GuiChest.class)
public abstract class VanillaChestHoverMixin extends GuiContainer {
    protected VanillaChestHoverMixin(Container container) {
        super(container);
    }

    @Redirect(method = "drawScreen", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/inventory/GuiChest;renderHoveredToolTip(II)V"),
            require = 0)
    private void setworked$drawChestHover(GuiChest screen, int x, int y) {
        Slot slot = getSlotUnderMouse();
        if (slot != null && slot.getHasStack()) {
            ItemHover.draw(screen, slot.getStack(), () -> renderHoveredToolTip(x, y));
        } else {
            renderHoveredToolTip(x, y);
        }
    }

    @Override
    public List<String> getItemToolTip(ItemStack stack) {
        return ItemHover.formatVanillaChest(stack, () -> super.getItemToolTip(stack));
    }
}
