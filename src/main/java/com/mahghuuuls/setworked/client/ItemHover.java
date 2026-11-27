package com.mahghuuuls.setworked.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Identifies the item and tooltip list returned to a qualified hover renderer. */
public final class ItemHover {
    private static final ThreadLocal<ItemHover> CURRENT = new ThreadLocal<>();

    private final GuiScreen screen;
    private final EntityPlayer viewer;
    private final ItemStack stack;
    private IdentityHashMap<List<String>, Consumer<List<String>>> edits;
    private boolean vanillaChestFormatter;

    private ItemHover(GuiScreen screen, EntityPlayer viewer, ItemStack stack) {
        this.screen = screen;
        this.viewer = viewer;
        this.stack = stack;
    }

    public static boolean isChest(GuiScreen screen) {
        return screen != null && screen.getClass() == GuiChest.class;
    }

    public static boolean isSupportedScreen(GuiScreen screen) {
        return isChest(screen) || screen != null && screen.getClass() == GuiInventory.class;
    }

    public static void draw(GuiScreen screen, ItemStack stack, Runnable draw) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (!isSupportedScreen(screen) || screen != minecraft.currentScreen || minecraft.player == null) {
            draw.run();
            return;
        }
        ItemHover previous = CURRENT.get();
        CURRENT.set(new ItemHover(screen, minecraft.player, stack));
        try {
            draw.run();
        } finally {
            if (previous == null) {
                CURRENT.remove();
            } else {
                CURRENT.set(previous);
            }
        }
    }

    public static List<String> format(ItemStack stack, Supplier<List<String>> formatter) {
        return format(stack, formatter, false);
    }

    public static List<String> formatVanillaChest(ItemStack stack, Supplier<List<String>> formatter) {
        return format(stack, formatter, true);
    }

    private static List<String> format(ItemStack stack, Supplier<List<String>> formatter, boolean vanillaChest) {
        ItemHover current = CURRENT.get();
        if (current == null || current.stack != stack || current.edits != null) {
            return formatter.get();
        }
        current.edits = new IdentityHashMap<>();
        current.vanillaChestFormatter = vanillaChest;
        try {
            List<String> drawn = formatter.get();
            Consumer<List<String>> edit = current.edits.get(drawn);
            Minecraft minecraft = Minecraft.getMinecraft();
            if (edit != null && current.screen == minecraft.currentScreen && current.viewer == minecraft.player) {
                edit.accept(drawn);
            }
            return drawn;
        } finally {
            current.edits = null;
            current.vanillaChestFormatter = false;
        }
    }

    static boolean defer(ItemTooltipEvent event, Consumer<List<String>> edit) {
        return defer(event, edit, false);
    }

    static boolean deferBeforeAdditions(ItemTooltipEvent event, Consumer<List<String>> edit) {
        return defer(event, edit, true);
    }

    private static boolean defer(ItemTooltipEvent event, Consumer<List<String>> edit, boolean beforeAdditions) {
        ItemHover current = CURRENT.get();
        if (current == null || !current.matches(event)) {
            return false;
        }
        current.edits.merge(event.getToolTip(), edit, (queued, added) ->
                beforeAdditions ? added.andThen(queued) : queued.andThen(added));
        return true;
    }

    static boolean isVanillaChestFormatter(ItemTooltipEvent event) {
        ItemHover current = CURRENT.get();
        return current != null && current.vanillaChestFormatter && current.matches(event);
    }

    static boolean isFormatting(ItemTooltipEvent event) {
        ItemHover current = CURRENT.get();
        return current != null && current.matches(event);
    }

    private boolean matches(ItemTooltipEvent event) {
        return edits != null && screen == Minecraft.getMinecraft().currentScreen
                && viewer == event.getEntityPlayer() && stack == event.getItemStack();
    }
}
