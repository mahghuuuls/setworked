package com.mahghuuuls.setworked.integration.aether;

import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class AetherSourceTest {
    @BeforeAll
    static void registerVanillaItems() {
        Bootstrap.register();
    }

    @Test
    void mapsIdenticalLookingStacksOnlyToTheirActualRing() {
        ItemStack first = new ItemStack(Items.STICK);
        ItemStack second = first.copy();
        AetherSource.Glove left = AetherSource.selectedRing(first, first, second);
        assertEquals("baubles:1", left.ringKey);
        assertSame(first, left.stack);
        assertNull(left.failure);
        AetherSource.Glove right = AetherSource.selectedRing(second, first, second);
        assertEquals("baubles:2", right.ringKey);
        assertSame(second, right.stack);
        assertNull(right.failure);
    }

    @Test
    void withholdsAliasedDisagreeingOrMissingRingSelections() {
        ItemStack first = new ItemStack(Items.STICK);
        ItemStack second = first.copy();
        assertUnavailable(AetherSource.selectedRing(first, first, first));
        assertUnavailable(AetherSource.selectedRing(first.copy(), first, second));
        assertUnavailable(AetherSource.selectedRing(first, ItemStack.EMPTY, ItemStack.EMPTY));
        assertUnavailable(AetherSource.selectedRing(ItemStack.EMPTY, first, second));
    }

    private static void assertUnavailable(AetherSource.Glove glove) {
        assertNull(glove.ringKey);
        assertSame(ItemStack.EMPTY, glove.stack);
        assertNotNull(glove.failure);
    }
}
