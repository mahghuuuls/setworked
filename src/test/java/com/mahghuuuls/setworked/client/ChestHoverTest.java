package com.mahghuuuls.setworked.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.util.ITooltipFlag.TooltipFlags;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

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
            ChestHover.draw(chest, stack, () -> {
                assertSame(visible, ChestHover.format(stack, () -> {
                    assertSame(background, ChestHover.format(stack, () -> {
                        assertTrue(ChestHover.defer(event(background, stack, viewer), list -> list.add("background")));
                        return background;
                    }));
                    assertTrue(ChestHover.defer(event(visible, stack, viewer), list -> list.add("managed")));
                    return visible;
                }));
            });
        }
        assertEquals(Collections.singletonList("native"), background);
        assertEquals("managed", visible.get(1));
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
            ChestHover.draw(chest, stack, () -> ChestHover.format(stack, () -> {
                assertFalse(ChestHover.defer(event(visible, stack, otherViewer), list -> list.add("wrong viewer")));
                assertFalse(ChestHover.defer(event(visible, mock(ItemStack.class), viewer), list -> list.add("wrong stack")));
                minecraft.currentScreen = mock(GuiScreen.class);
                assertFalse(ChestHover.defer(event(visible, stack, viewer), list -> list.add("wrong screen")));
                minecraft.currentScreen = chest;
                assertTrue(ChestHover.defer(event(visible, stack, viewer), list -> list.add("old viewer")));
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
            assertThrows(IllegalStateException.class, () -> ChestHover.draw(chest, stack, () ->
                    ChestHover.format(stack, () -> {
                        assertTrue(ChestHover.defer(tooltipEvent, list -> list.add("aborted")));
                        throw new IllegalStateException("aborted formatter");
                    })));
            ChestHover.format(stack, () -> {
                assertFalse(ChestHover.defer(tooltipEvent, list -> list.add("background")));
                return visible;
            });
            ChestHover.draw(chest, stack, () -> ChestHover.format(stack, () -> {
                assertTrue(ChestHover.defer(tooltipEvent, list -> list.add("fresh")));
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
