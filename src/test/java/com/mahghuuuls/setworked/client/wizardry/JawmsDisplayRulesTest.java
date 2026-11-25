package com.mahghuuuls.setworked.client.wizardry;

import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.wizardry.WizardrySource;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JawmsDisplayRulesTest {
    private static final IntegrationSet SAGE = WizardrySource.SAGE_NEUTRAL;

    @Test
    void rejectsInactiveEfficiencyAndUnverifiedGeneratedSlots() {
        JawmsDisplayRules disabled = new JawmsDisplayRules(2, false, 20,
                Collections.emptySet(), Collections.emptyMap());
        assertEquals("the JAWMS Sage set efficiency is off", disabled.skipReason(SAGE, ItemStack.EMPTY, null));

        Set<ResourceLocation> incomplete = new HashSet<>();
        incomplete.add(SAGE.item(EntityEquipmentSlot.HEAD));
        incomplete.add(SAGE.item(EntityEquipmentSlot.CHEST));
        incomplete.add(SAGE.item(EntityEquipmentSlot.LEGS));
        JawmsDisplayRules missing = new JawmsDisplayRules(3, true, 20, incomplete, Collections.emptyMap());
        assertEquals("a Sage piece does not use the JAWMS generated armor layer",
                missing.skipReason(SAGE, ItemStack.EMPTY, null));
    }

    @Test
    void aConfiguredWildcardSuppressesAnOtherwiseGeneratedSlot() {
        Set<ResourceLocation> generated = new HashSet<>();
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            if (slot.getSlotType() == EntityEquipmentSlot.Type.ARMOR) {
                generated.add(SAGE.item(slot));
            }
        }
        JawmsDisplayRules overridden = new JawmsDisplayRules(4, true, 20, generated,
                Collections.singletonMap(SAGE.item(EntityEquipmentSlot.HEAD), Collections.singleton(-1)));
        assertEquals("a Sage piece does not use the JAWMS generated armor layer",
                overridden.skipReason(SAGE, ItemStack.EMPTY, null));
    }
}
