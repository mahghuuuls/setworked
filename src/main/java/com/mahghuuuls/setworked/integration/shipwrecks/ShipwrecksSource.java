package com.mahghuuuls.setworked.integration.shipwrecks;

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

public final class ShipwrecksSource {
    public static final String MOD_ID = "shipwrecks_winslow";
    public static final IntegrationSet DIVING_SUIT = new IntegrationSet(MOD_ID, "setworked:shipwrecks_winslow_diving_suit",
            Collections.singletonMap("setworked:shipwrecks_winslow_diving_suit_water_breathing",
                    "setworked.shipwrecks_winslow_diving_suit.water_breathing"),
            "diving_helmet", "diving_chest", "diving_legs", "diving_boots", null, true);

    private static final String DIVING_ARMOR = "winslow.shipwrecks.Items.DivingArmor";
    private static final HashCode VERIFIED_ARTIFACT = HashCode.fromString(
            "b3e7832bdb3c31ea52a0641d8b42562f0de4c83b1aa35872e13d9c4a200eb9ea");

    private ShipwrecksSource() {
    }

    public static SourceReadiness readiness() {
        ModContainer source = Loader.instance().getIndexedModList().get(MOD_ID);
        if (source == null) {
            return SourceReadiness.ABSENT;
        }
        try {
            if (!"2.0.0".equals(source.getVersion())
                    || !VERIFIED_ARTIFACT.equals(Files.asByteSource(source.getSource()).hash(Hashing.sha256()))) {
                return SourceReadiness.unavailable(false, "the installed Shipwrecks artifact is outside the verified 2.0.0 profile");
            }
        } catch (IOException | RuntimeException failure) {
            return SourceReadiness.unavailable(false, "the installed Shipwrecks artifact could not be read");
        }
        for (Map.Entry<EntityEquipmentSlot, ResourceLocation> piece : DIVING_SUIT.armor().entrySet()) {
            Item item = ForgeRegistries.ITEMS.getValue(piece.getValue());
            if (!(item instanceof ItemArmor) || ((ItemArmor) item).armorType != piece.getKey()
                    || !DIVING_ARMOR.equals(item.getClass().getName())) {
                return SourceReadiness.unavailable(false, "the expected Shipwrecks Diving Suit could not be verified");
            }
        }
        return SourceReadiness.READY;
    }
}
