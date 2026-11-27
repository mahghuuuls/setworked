package com.mahghuuuls.setworked.integration.betterend;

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
import java.util.Collections;
import java.util.Map;

public final class BetterEndSource {
    public static final String MOD_ID = "betterendforge";
    public static final IntegrationSet CRYSTALITE = new IntegrationSet(MOD_ID, "setworked:betterendforge_crystalite",
            Collections.singletonMap("setworked:betterendforge_crystalite_regeneration",
                    "setworked.betterendforge_crystalite.regeneration"),
            "crystalite_helmet", "crystalite_chestplate", "crystalite_leggings", "crystalite_boots", null, true);

    private static final String CRYSTALITE_ARMOR = "mod.beethoven92.betterendforge.common.item.CrystaliteArmor";
    private static final HashCode VERIFIED_ARTIFACT = HashCode.fromString(
            "04c4ab287c203f51bb12ade6c22e453f0bdc3a7104cd226612aef6eadc3c7dca");

    private BetterEndSource() {
    }

    public static SourceReadiness readiness() {
        ModContainer mod = Loader.instance().getIndexedModList().get(MOD_ID);
        if (mod == null) {
            return SourceReadiness.ABSENT;
        }
        try {
            if (!"1.1.1".equals(mod.getVersion())
                    || !VERIFIED_ARTIFACT.equals(Files.asByteSource(mod.getSource()).hash(Hashing.sha256()))) {
                return SourceReadiness.unavailable(false, "the installed BetterEnd artifact is outside the verified 1.3.9 profile");
            }
        } catch (IOException | RuntimeException failure) {
            return SourceReadiness.unavailable(false, "the installed BetterEnd artifact could not be read");
        }

        for (Map.Entry<EntityEquipmentSlot, ResourceLocation> piece : CRYSTALITE.armor().entrySet()) {
            Item item = ForgeRegistries.ITEMS.getValue(piece.getValue());
            if (!(item instanceof ItemArmor) || ((ItemArmor) item).armorType != piece.getKey()
                    || !CRYSTALITE_ARMOR.equals(item.getClass().getName())) {
                return SourceReadiness.unavailable(false, "the expected Crystalite armor could not be verified");
            }
        }
        return SourceReadiness.READY;
    }
}
