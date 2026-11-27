package com.mahghuuuls.setworked.integration.dungeonadditions;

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

public final class DungeonAdditionsSource {
    public static final String MOD_ID = "da";
    public static final String FLAME_ARMOR = "com.dungeon_additions.da.items.armor.ModArmorBase";
    public static final String DRAUGR_HELMET = "com.dungeon_additions.da.items.armor.ModDraugrHelmet";
    public static final String DRAUGR_CHESTPLATE = "com.dungeon_additions.da.items.armor.DraugrArmorBase";

    public static final IntegrationSet FLAME = new IntegrationSet(MOD_ID, "setworked:da_flame_metal",
            "setworked:da_flame_metal_fire_resistance", "setworked.da_flame_metal.fire_resistance",
            "flame_helmet", "flame_chestplate", "flame_leggings", "flame_boots");
    public static final IntegrationSet DRAUGR = new IntegrationSet(MOD_ID, "setworked:da_draugr",
            "setworked:da_draugr_hurt_strength", "setworked.da_draugr.hurt_strength",
            "draugr_helmet", "draugr_chestplate", null, null);

    private static final String CONFIG = "com.dungeon_additions.da.config.ModConfig";
    private static final HashCode VERIFIED_ARTIFACT = HashCode.fromString(
            "5dfc1c4dc3897d716c1251c89455caf55a4d49e768938971e947ea1b55e79c47");

    private final SourceReadiness installed;

    private DungeonAdditionsSource(SourceReadiness installed) {
        this.installed = installed;
    }

    public static DungeonAdditionsSource open() {
        ModContainer mod = Loader.instance().getIndexedModList().get(MOD_ID);
        if (mod == null) {
            return new DungeonAdditionsSource(SourceReadiness.ABSENT);
        }
        try {
            if ("0.1.7.5".equals(mod.getVersion())
                    && VERIFIED_ARTIFACT.equals(Files.asByteSource(mod.getSource()).hash(Hashing.sha256()))) {
                return new DungeonAdditionsSource(SourceReadiness.READY);
            }
        } catch (IOException | RuntimeException failure) {
            return new DungeonAdditionsSource(SourceReadiness.unavailable(false,
                    "the installed Unseen's Dungeon Additions artifact could not be read"));
        }
        return new DungeonAdditionsSource(SourceReadiness.unavailable(false,
                "the installed Unseen's Dungeon Additions artifact is outside the verified 1.7.5 profile"));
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
                    || !armorClass(set, slot).equals(item.getClass().getName())) {
                return SourceReadiness.unavailable(false, "the expected Unseen's Dungeon Additions armor could not be verified");
            }
        }
        try {
            Class<?> config = Class.forName(CONFIG, false, DungeonAdditionsSource.class.getClassLoader());
            if (set == FLAME && !config.getField("flame_metal_fire_resistance").getBoolean(null)) {
                return SourceReadiness.unavailable(true,
                        "enable Flame Metal Fire Resistance in UnseensDungeonAdditions/general_config.cfg to show its mirror");
            }
            if (set == DRAUGR && config.getField("champion_armor_chance").getInt(null) < 1) {
                return SourceReadiness.unavailable(true,
                        "Frostborn Armor Ability Chance must be positive in UnseensDungeonAdditions/general_config.cfg");
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException failure) {
            return SourceReadiness.unavailable(true, "the effective Unseen's Dungeon Additions armor settings could not be read");
        }
        return installed;
    }

    private static String armorClass(IntegrationSet set, EntityEquipmentSlot slot) {
        if (set == FLAME) {
            return FLAME_ARMOR;
        }
        return slot == EntityEquipmentSlot.HEAD ? DRAUGR_HELMET : DRAUGR_CHESTPLATE;
    }
}
