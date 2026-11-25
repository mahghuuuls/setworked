package com.mahghuuuls.setworked.client.wizardry;

import com.mahghuuuls.setworked.integration.IntegrationSet;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;

import java.util.Map;
import java.util.Set;

/** The relevant facts from one accepted JAWMS rules packet. */
public final class JawmsDisplayRules {
    private static final EntityEquipmentSlot[] ARMOR = {
            EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET
    };
    private static final int WILDCARD_METADATA = -1;

    private final long revision;
    private final boolean armorEfficiency;
    private final double points;
    private final Set<ResourceLocation> generated;
    private final Map<ResourceLocation, Set<Integer>> configured;

    JawmsDisplayRules(long revision, boolean armorEfficiency, double points, Set<ResourceLocation> generated,
                      Map<ResourceLocation, Set<Integer>> configured) {
        this.revision = revision;
        this.armorEfficiency = armorEfficiency;
        this.points = points;
        this.generated = generated;
        this.configured = configured;
    }

    public long revision() {
        return revision;
    }

    public String skipReason(IntegrationSet set, ItemStack hovered, EntityPlayer viewer) {
        if (!armorEfficiency || points <= 0.0) {
            return "the JAWMS Sage set efficiency is off";
        }
        for (EntityEquipmentSlot slot : ARMOR) {
            ResourceLocation expected = set.item(slot);
            if (!generated.contains(expected) || overrides(expected, WILDCARD_METADATA)) {
                return "a Sage piece does not use the JAWMS generated armor layer";
            }
            if (viewer != null) {
                ItemStack worn = viewer.getItemStackFromSlot(slot);
                if (expected.equals(worn.getItem().getRegistryName()) && overrides(expected, worn.getMetadata())) {
                    return "a worn Sage piece uses a configured JAWMS item layer";
                }
            }
        }
        return overrides(hovered.getItem().getRegistryName(), hovered.getMetadata())
                ? "this Sage piece uses a configured JAWMS item layer" : null;
    }

    public String displayPoints() {
        return points == Math.rint(points) && points <= Long.MAX_VALUE ? Long.toString((long) points) : Double.toString(points);
    }

    public String expectedSourceLine() {
        return TextFormatting.AQUA + "+" + displayPoints() + " nonmatching spell efficiency";
    }

    private boolean overrides(ResourceLocation item, int metadata) {
        Set<Integer> configuredMetadata = configured.get(item);
        return configuredMetadata != null
                && (configuredMetadata.contains(WILDCARD_METADATA) || configuredMetadata.contains(metadata));
    }
}
