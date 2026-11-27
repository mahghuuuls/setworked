package com.mahghuuuls.setworked.integration.endexpansion;

import com.google.common.collect.ImmutableMap;
import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.SourceReadiness;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.io.IOException;
import java.util.Map;

public final class EndExpansionSource {
    public static final String MOD_ID = "ee";
    public static final String ARMOR_BASE = "com.example.structure.items.armor.ModArmorBase";
    public static final String LAMENTED_CHESTPLATE = "com.example.structure.items.armor.ArmorLamented";
    public static final String LAMENTED_HELMET = "com.example.structure.items.armor.ArmorLamentedHelmet";

    public static final IntegrationSet DARK = armor("dark", "clear_corrupted", false);
    public static final IntegrationSet LAMENTED = armor("lamented", "recovery", false);
    public static final IntegrationSet ENDFALL = armor("endfall", "speed_and_jump", true);
    public static final IntegrationSet CORDIUM = new IntegrationSet(MOD_ID, "setworked:ee_cordium",
            ImmutableMap.of("setworked:ee_cordium_haste", "setworked.ee_cordium.haste",
                    "setworked:ee_cordium_glowing", "setworked.ee_cordium.glowing"),
            "amber_helmet", "amber_chestplate", "amber_leggings", "amber_boots", null, false);

    private static final HashCode VERIFIED_ARTIFACT = HashCode.fromString(
            "5138d5452f9e9abd5a0ccb9483d83be52b0607ba24bed2896a863fc8e7d6105a");
    private final SourceReadiness installed;

    private EndExpansionSource(SourceReadiness installed) {
        this.installed = installed;
    }

    private static IntegrationSet armor(String family, String effect, boolean fullArmor) {
        String id = MOD_ID + "_" + family;
        return new IntegrationSet(MOD_ID, "setworked:" + id, "setworked:" + id + "_" + effect,
                "setworked." + id + "." + effect, family + "_helmet", family + "_chestplate",
                fullArmor ? family + "_leggings" : null, fullArmor ? family + "_boots" : null);
    }

    public static EndExpansionSource open() {
        ModContainer mod = Loader.instance().getIndexedModList().get(MOD_ID);
        if (mod == null) {
            return new EndExpansionSource(SourceReadiness.ABSENT);
        }
        try {
            if ("0.1.3".equals(mod.getVersion())
                    && VERIFIED_ARTIFACT.equals(Files.asByteSource(mod.getSource()).hash(Hashing.sha256()))) {
                return new EndExpansionSource(SourceReadiness.READY);
            }
        } catch (IOException | RuntimeException failure) {
            return new EndExpansionSource(SourceReadiness.unavailable(false,
                    "the installed End Expansion artifact could not be read"));
        }
        return new EndExpansionSource(SourceReadiness.unavailable(false,
                "the installed End Expansion artifact is outside the verified 1.3 profile"));
    }

    public boolean verifiedArtifact() {
        return installed.hasVerifiedEquipment();
    }

    public SourceReadiness readiness(IntegrationSet set) {
        if (!verifiedArtifact()) {
            return installed;
        }
        for (Map.Entry<EntityEquipmentSlot, ResourceLocation> piece : set.armor().entrySet()) {
            EntityEquipmentSlot slot = piece.getKey();
            Item item = ForgeRegistries.ITEMS.getValue(piece.getValue());
            if (!(item instanceof ItemArmor) || ((ItemArmor) item).armorType != slot
                    || !item.getClass().getName().equals(armorClass(set, slot))) {
                return SourceReadiness.unavailable(false, "the expected End Expansion armor could not be verified");
            }
        }
        return installed;
    }

    private static String armorClass(IntegrationSet set, EntityEquipmentSlot slot) {
        if (set == LAMENTED) {
            return slot == EntityEquipmentSlot.HEAD ? LAMENTED_HELMET : LAMENTED_CHESTPLATE;
        }
        return ARMOR_BASE;
    }
}
