package com.mahghuuuls.setworked.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Identifies the tooltip list returned to the actual chest or ingredient hover renderer. */
public final class ChestHover {
    private static final ThreadLocal<ChestHover> CURRENT = new ThreadLocal<>();

    private final GuiScreen screen;
    private final EntityPlayer viewer;
    private final ItemStack stack;
    private IdentityHashMap<List<String>, Consumer<List<String>>> edits;

    private ChestHover(GuiScreen screen, EntityPlayer viewer, ItemStack stack) {
        this.screen = screen;
        this.viewer = viewer;
        this.stack = stack;
    }

    public static boolean isChest(GuiScreen screen) {
        return screen != null && screen.getClass() == GuiChest.class;
    }

    public static void draw(GuiScreen screen, ItemStack stack, Runnable draw) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (!isChest(screen) || screen != minecraft.currentScreen || minecraft.player == null) {
            draw.run();
            return;
        }
        ChestHover previous = CURRENT.get();
        CURRENT.set(new ChestHover(screen, minecraft.player, stack));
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
        ChestHover current = CURRENT.get();
        if (current == null || current.stack != stack || current.edits != null) {
            return formatter.get();
        }
        current.edits = new IdentityHashMap<>();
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
        }
    }

    static boolean defer(ItemTooltipEvent event, Consumer<List<String>> edit) {
        ChestHover current = CURRENT.get();
        Minecraft minecraft = Minecraft.getMinecraft();
        if (current == null || current.edits == null || current.screen != minecraft.currentScreen
                || current.viewer != event.getEntityPlayer() || current.stack != event.getItemStack()) {
            return false;
        }
        current.edits.putIfAbsent(event.getToolTip(), edit);
        return true;
    }
}
