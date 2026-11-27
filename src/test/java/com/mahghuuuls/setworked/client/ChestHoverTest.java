package com.mahghuuuls.setworked.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.util.ITooltipFlag.TooltipFlags;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class ChestHoverTest {
    @Test
    void editsOnlyTheReturnedListEvenWhenANestedTooltipHasIdenticalLines() {
        Minecraft minecraft = mock(Minecraft.class);
        GuiChest chest = mock(GuiChest.class);
        EntityPlayerSP viewer = mock(EntityPlayerSP.class);
        ItemStack stack = mock(ItemStack.class);
        minecraft.currentScreen = chest;
        minecraft.player = viewer;
        List<String> visible = tooltip();
        List<String> background = tooltip();
        try (MockedStatic<Minecraft> game = mockStatic(Minecraft.class)) {
            game.when(Minecraft::getMinecraft).thenReturn(minecraft);
            ItemHover.draw(chest, stack, () -> {
                assertSame(visible, ItemHover.format(stack, () -> {
                    assertSame(background, ItemHover.format(stack, () -> {
                        assertTrue(ItemHover.defer(event(background, stack, viewer), list -> list.add("background")));
                        return background;
                    }));
                    assertTrue(ItemHover.defer(event(visible, stack, viewer), list -> list.add("managed")));
                    return visible;
                }));
            });
        }
        assertEquals(Collections.singletonList("native"), background);
        assertEquals("managed", visible.get(1));
    }

    @Test
    void crystaliteCorrectionAndManagedBlockTouchOnlyTheReturnedList() {
        Minecraft minecraft = mock(Minecraft.class);
        GuiChest chest = mock(GuiChest.class);
        EntityPlayerSP viewer = mock(EntityPlayerSP.class);
        ItemStack stack = mock(ItemStack.class);
        minecraft.currentScreen = chest;
        minecraft.player = viewer;
        String raw = "§9 +1 attribute.name.attribute.name.generic.blindness_resistance";
        List<String> visible = new ArrayList<>(Arrays.asList("Crystalite Helmet", new String(raw)));
        List<String> background = new ArrayList<>(Arrays.asList("Crystalite Helmet", new String(raw)));
        ItemTooltipEvent rendered = event(visible, stack, viewer);
        ItemTooltipEvent nested = event(background, stack, viewer);
        OwnedTooltipLines renderedLine = CrystaliteTooltip.rawLine(visible);
        OwnedTooltipLines nestedLine = CrystaliteTooltip.rawLine(background);

        try (MockedStatic<Minecraft> game = mockStatic(Minecraft.class);
             MockedStatic<ClientHooks> client = mockStatic(ClientHooks.class);
             MockedStatic<CrystaliteTooltip> source = mockStatic(CrystaliteTooltip.class)) {
            game.when(Minecraft::getMinecraft).thenReturn(minecraft);
            client.when(() -> ClientHooks.mayCorrectCrystalite(rendered)).thenReturn(true);
            client.when(() -> ClientHooks.mayCorrectCrystalite(nested)).thenReturn(true);
            source.when(() -> CrystaliteTooltip.hasUntranslatedOriginal(rendered)).thenReturn(true);
            source.when(() -> CrystaliteTooltip.hasUntranslatedOriginal(nested)).thenReturn(true);
            ItemHover.draw(chest, stack, () -> ItemHover.format(stack, () -> {
                ItemHover.format(stack, () -> {
                    TooltipCoordinator.INSTANCE.finishCrystalite(nested, nestedLine, true);
                    return background;
                });
                assertTrue(ItemHover.defer(rendered, list -> list.add("managed")));
                TooltipCoordinator.INSTANCE.finishCrystalite(rendered, renderedLine, true);
                assertTrue(visible.contains(raw));
                return visible;
            }));
        }

        assertEquals(Arrays.asList("Crystalite Helmet", raw), background);
        assertEquals(Arrays.asList("Crystalite Helmet", "managed"), visible);
    }

    @Test
    void verifiesTheCompleteVanillaColoringBeforeRemovingOneSourceLine() {
        Minecraft minecraft = mock(Minecraft.class);
        GuiChest chest = mock(GuiChest.class);
        EntityPlayerSP viewer = mock(EntityPlayerSP.class);
        ItemStack stack = mock(ItemStack.class);
        Item item = mock(Item.class);
        when(stack.getItem()).thenReturn(item);
        when(item.getForgeRarity(stack)).thenReturn(EnumRarity.RARE);
        minecraft.currentScreen = chest;
        minecraft.player = viewer;
        String raw = "§9 +1 attribute.name.attribute.name.generic.blindness_resistance";
        try (MockedStatic<Minecraft> game = mockStatic(Minecraft.class);
             MockedStatic<ClientHooks> client = mockStatic(ClientHooks.class)) {
            game.when(Minecraft::getMinecraft).thenReturn(minecraft);
            for (boolean altersNeighbor : new boolean[]{false, true}) {
                List<String> lines = new ArrayList<>(Arrays.asList("Crystalite Helmet", new String(raw), "lore"));
                ItemTooltipEvent tooltip = event(lines, stack, viewer);
                OwnedTooltipLines captured = CrystaliteTooltip.rawLine(lines);
                client.when(() -> ClientHooks.mayCorrectCrystalite(tooltip)).thenReturn(true);
                try (MockedStatic<CrystaliteTooltip> source = mockStatic(CrystaliteTooltip.class)) {
                    source.when(() -> CrystaliteTooltip.hasUntranslatedOriginal(tooltip)).thenReturn(true);
                    ItemHover.draw(chest, stack, () -> ItemHover.formatVanillaChest(stack, () -> {
                        ItemHover.defer(tooltip, current -> current.add("managed"));
                        TooltipCoordinator.INSTANCE.finishCrystalite(tooltip, captured, true);
                        lines.set(0, EnumRarity.RARE.getColor() + lines.get(0));
                        lines.set(1, TextFormatting.GRAY + lines.get(1));
                        lines.set(2, TextFormatting.GRAY + (altersNeighbor ? "altered lore" : lines.get(2)));
                        return lines;
                    }));
                }
                String name = EnumRarity.RARE.getColor() + "Crystalite Helmet";
                if (altersNeighbor) {
                    assertEquals(Arrays.asList(name, TextFormatting.GRAY + raw, TextFormatting.GRAY + "altered lore",
                            "managed"), lines);
                } else {
                    assertEquals(Arrays.asList(name, TextFormatting.GRAY + "lore", "managed"), lines);
                }
            }
        }
    }

    @Test
    void rejectsOtherStackViewerScreenAndViewerChangeBeforeFormattingReturns() {
        Minecraft minecraft = mock(Minecraft.class);
        GuiChest chest = mock(GuiChest.class);
        EntityPlayerSP viewer = mock(EntityPlayerSP.class);
        EntityPlayerSP otherViewer = mock(EntityPlayerSP.class);
        ItemStack stack = mock(ItemStack.class);
        minecraft.currentScreen = chest;
        minecraft.player = viewer;
        List<String> visible = tooltip();
        try (MockedStatic<Minecraft> game = mockStatic(Minecraft.class)) {
            game.when(Minecraft::getMinecraft).thenReturn(minecraft);
            ItemHover.draw(chest, stack, () -> ItemHover.format(stack, () -> {
                assertFalse(ItemHover.defer(event(visible, stack, otherViewer), list -> list.add("wrong viewer")));
                assertFalse(ItemHover.defer(event(visible, mock(ItemStack.class), viewer), list -> list.add("wrong stack")));
                minecraft.currentScreen = mock(GuiScreen.class);
                assertFalse(ItemHover.defer(event(visible, stack, viewer), list -> list.add("wrong screen")));
                minecraft.currentScreen = chest;
                assertTrue(ItemHover.defer(event(visible, stack, viewer), list -> list.add("old viewer")));
                minecraft.player = otherViewer;
                return visible;
            }));
        }
        assertEquals(Collections.singletonList("native"), visible);
    }

    @Test
    void clearsExceptionalFormatAndDrawScopesBeforeTheNextRequest() {
        Minecraft minecraft = mock(Minecraft.class);
        GuiChest chest = mock(GuiChest.class);
        EntityPlayerSP viewer = mock(EntityPlayerSP.class);
        ItemStack stack = mock(ItemStack.class);
        minecraft.currentScreen = chest;
        minecraft.player = viewer;
        List<String> visible = tooltip();
        ItemTooltipEvent tooltipEvent = event(visible, stack, viewer);
        try (MockedStatic<Minecraft> game = mockStatic(Minecraft.class)) {
            game.when(Minecraft::getMinecraft).thenReturn(minecraft);
            assertThrows(IllegalStateException.class, () -> ItemHover.draw(chest, stack, () ->
                    ItemHover.format(stack, () -> {
                        assertTrue(ItemHover.defer(tooltipEvent, list -> list.add("aborted")));
                        throw new IllegalStateException("aborted formatter");
                    })));
            ItemHover.format(stack, () -> {
                assertFalse(ItemHover.defer(tooltipEvent, list -> list.add("background")));
                return visible;
            });
            ItemHover.draw(chest, stack, () -> ItemHover.format(stack, () -> {
                assertTrue(ItemHover.defer(tooltipEvent, list -> list.add("fresh")));
                return visible;
            }));
        }
        assertEquals("fresh", visible.get(1));
        assertEquals(2, visible.size());
    }

    private static List<String> tooltip() {
        return new ArrayList<>(Collections.singletonList("native"));
    }

    private static ItemTooltipEvent event(List<String> lines, ItemStack stack, EntityPlayerSP viewer) {
        return new ItemTooltipEvent(stack, viewer, lines, TooltipFlags.NORMAL);
    }
}
