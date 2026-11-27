package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.integration.betterend.BetterEndSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag.TooltipFlags;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventBus;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.IEventListener;
import net.minecraftforge.fml.common.eventhandler.ListenerList;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

final class CrystaliteTooltip {
    private static final String RAW_KEY = "attribute.name." + BetterEndSource.BLINDNESS_ATTRIBUTE;
    private static final String RAW_LINE = TextFormatting.BLUE + " +1 " + RAW_KEY;
    private static final ThreadLocal<Map<ItemTooltipEvent, Capture>> PENDING = new ThreadLocal<>();
    private static final IEventListener BEFORE = CrystaliteTooltip::before;
    private static final IEventListener AFTER = CrystaliteTooltip::after;
    private static int busId = -1;

    private CrystaliteTooltip() {
    }

    static void install() {
        try {
            Field id = EventBus.class.getDeclaredField("busID");
            id.setAccessible(true);
            busId = id.getInt(MinecraftForge.EVENT_BUS);
            ListenerList listeners = new ItemTooltipEvent(ItemStack.EMPTY, null, Collections.emptyList(),
                    TooltipFlags.NORMAL).getListenerList();
            listeners.register(busId, EventPriority.HIGHEST, BEFORE);
            listeners.register(busId, EventPriority.LOWEST, AFTER);
        } catch (ReflectiveOperationException | RuntimeException unavailable) {
            busId = -1;
        }
    }

    private static void before(Event event) {
        if (busId < 0 || !(event instanceof ItemTooltipEvent)) {
            return;
        }
        ItemTooltipEvent tooltip = (ItemTooltipEvent) event;
        if ((tooltip.getFlags() != TooltipFlags.NORMAL && tooltip.getFlags() != TooltipFlags.ADVANCED)
                || !ClientHooks.mayCorrectCrystalite(tooltip) || !hasUntranslatedOriginal(tooltip)) {
            return;
        }
        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        boolean scoped = ItemHover.isFormatting(tooltip);
        if (!scoped && (screen.getClass() != GuiInventory.class || !inVanillaInventoryHover())) {
            return;
        }

        ListenerList list = tooltip.getListenerList();
        IEventListener[] listeners = list.getListeners(busId);
        if (listeners.length < 3 || listeners[0] != EventPriority.HIGHEST || listeners[1] != BEFORE) {
            return;
        }
        if (listeners[listeners.length - 1] != AFTER) {
            // The current dispatch already has its listener order. Only a later hover can use the new order.
            list.unregister(busId, AFTER);
            list.register(busId, EventPriority.LOWEST, AFTER);
            return;
        }
        OwnedTooltipLines original = rawLine(tooltip.getToolTip());
        if (original != null) {
            Map<ItemTooltipEvent, Capture> captures = PENDING.get();
            if (captures == null) {
                captures = new WeakHashMap<>();
                PENDING.set(captures);
            }
            captures.put(tooltip, new Capture(screen, original, listeners, scoped));
        }
    }

    private static void after(Event event) {
        Map<ItemTooltipEvent, Capture> captures = PENDING.get();
        if (captures == null) {
            return;
        }
        Capture captured = captures.remove(event);
        if (captures.isEmpty()) {
            PENDING.remove();
        }
        if (captured != null && captured.listeners == event.getListenerList().getListeners(busId)
                && captured.screen.get() == Minecraft.getMinecraft().currentScreen) {
            TooltipCoordinator.INSTANCE.finishCrystalite((ItemTooltipEvent) event, captured.original, captured.scoped);
        }
    }

    static boolean hasUntranslatedOriginal(ItemTooltipEvent event) {
        return BetterEndSource.hasOriginalHelmetModifier(event.getItemStack()) && !I18n.hasKey(RAW_KEY);
    }

    private static boolean inVanillaInventoryHover() {
        int tooltipCalls = 0;
        boolean slotRender = false;
        for (StackTraceElement frame : Thread.currentThread().getStackTrace()) {
            String method = frame.getMethodName();
            if (frame.getClassName().equals("net.minecraft.item.ItemStack")
                    && (method.equals("func_82840_a") || method.equals("getTooltip"))) {
                tooltipCalls++;
            } else if (frame.getClassName().equals("net.minecraft.client.gui.inventory.GuiContainer")
                    && (method.equals("func_191948_b") || method.equals("renderHoveredToolTip"))) {
                slotRender = true;
            } else if (frame.getClassName().equals("net.minecraft.client.gui.inventory.GuiInventory")
                    && (method.equals("func_73863_a") || method.equals("drawScreen"))) {
                return tooltipCalls == 1 && slotRender;
            }
        }
        return false;
    }

    static OwnedTooltipLines rawLine(List<String> lines) {
        String match = null;
        for (String line : lines) {
            if (RAW_LINE.equals(line)) {
                if (match != null) {
                    return null;
                }
                match = line;
            }
        }
        return match == null ? null : new OwnedTooltipLines(Collections.singletonList(match), -1);
    }

    private static final class Capture {
        private final WeakReference<GuiScreen> screen;
        private final OwnedTooltipLines original;
        private final IEventListener[] listeners;
        private final boolean scoped;

        private Capture(GuiScreen screen, OwnedTooltipLines original, IEventListener[] listeners, boolean scoped) {
            this.screen = new WeakReference<>(screen);
            this.original = original;
            this.listeners = listeners;
            this.scoped = scoped;
        }
    }
}
