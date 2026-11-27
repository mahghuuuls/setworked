package com.mahghuuuls.setworked.integration.stygian;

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

public final class StygianSource {
    public static final String MOD_ID = "stygian";
    public static final String CHESTPLATE = "fluke.stygian.block.item.ItemLunarChestplate";
    public static final String LEGGINGS = "fluke.stygian.block.item.ItemLunarLeggings";
    public static final IntegrationSet LUNAR = new IntegrationSet(MOD_ID, "setworked:stygian_lunar",
            "setworked:stygian_lunar_night_resistance", "setworked.stygian_lunar.night_resistance",
            null, "lunar_chestplate", "lunar_leggings", null);

    private static final HashCode VERIFIED_BETA = HashCode.fromString(
            "c2b61f050d3acac32857707730ce1dad118fa2a4d71d51daa903ea9dbb341b3d");

    private StygianSource() {
    }

    public static SourceReadiness readiness() {
        ModContainer source = Loader.instance().getIndexedModList().get(MOD_ID);
        if (source == null) {
            return SourceReadiness.ABSENT;
        }
        try {
            if (!VERIFIED_BETA.equals(Files.asByteSource(source.getSource()).hash(Hashing.sha256()))) {
                return SourceReadiness.unavailable(false, "Lunar armor requires the verified Stygian 2.1.2 beta artifact");
            }
        } catch (IOException | RuntimeException failure) {
            return SourceReadiness.unavailable(false, "the installed Stygian artifact could not be read");
        }
        for (Map.Entry<EntityEquipmentSlot, ResourceLocation> piece : LUNAR.armor().entrySet()) {
            EntityEquipmentSlot slot = piece.getKey();
            Item item = ForgeRegistries.ITEMS.getValue(piece.getValue());
            String expected = slot == EntityEquipmentSlot.CHEST ? CHESTPLATE : LEGGINGS;
            if (!(item instanceof ItemArmor) || ((ItemArmor) item).armorType != slot
                    || !expected.equals(item.getClass().getName())) {
                return SourceReadiness.unavailable(false, "the expected Lunar chestplate and leggings could not be verified");
            }
        }
        return SourceReadiness.READY;
    }
}
