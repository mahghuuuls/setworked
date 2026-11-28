package com.mahghuuuls.setworked.integration.ancientbeasts;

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

public final class AncientBeastsSource {
    public static final String MOD_ID = "ancientbeasts";
    public static final String HURT_MIRROR = "setworked:ancientbeasts_scale_hurt_tornadoes";
    public static final String INTERACTION_MIRROR = "setworked:ancientbeasts_scale_interact_tornadoes";
    public static final IntegrationSet SCALE = new IntegrationSet(MOD_ID, "setworked:ancientbeasts_scale",
            ImmutableMap.of(
                    HURT_MIRROR, "setworked.ancientbeasts_scale.hurt_tornadoes",
                    INTERACTION_MIRROR, "setworked.ancientbeasts_scale.interact_tornadoes"),
            "scale_hood", "scale_armor", null, null, null, true);

    private static final String SCALE_ARMOR = "com.unoriginal.beastslayer.items.ScaleArmor";
    private static final HashCode VERIFIED_ARTIFACT = HashCode.fromString(
            "2e23b4a14e4bddd051c5e00cabcaf5941d8f867641e694f909ee2e05033a1b03");

    private AncientBeastsSource() {
    }

    public static SourceReadiness readiness() {
        ModContainer mod = Loader.instance().getIndexedModList().get(MOD_ID);
        if (mod == null) {
            return SourceReadiness.ABSENT;
        }
        try {
            if (!"2.0.1".equals(mod.getVersion())
                    || !VERIFIED_ARTIFACT.equals(Files.asByteSource(mod.getSource()).hash(Hashing.sha256()))) {
                return SourceReadiness.unavailable(false,
                        "the installed Ancient Beasts artifact is outside the verified 2.0.1 profile");
            }
        } catch (IOException | RuntimeException failure) {
            return SourceReadiness.unavailable(false, "the installed Ancient Beasts artifact could not be read");
        }
        try {
            if (!settings().getField("isDesertRobesEnabled").getBoolean(null)) {
                return SourceReadiness.unavailable(false, "enable Desert Robes Enabled in ancientbeasts.cfg to register Scale armor");
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException failure) {
            return SourceReadiness.unavailable(false, "the Ancient Beasts Desert Robes setting could not be verified");
        }
        for (Map.Entry<EntityEquipmentSlot, ResourceLocation> piece : SCALE.armor().entrySet()) {
            Item item = ForgeRegistries.ITEMS.getValue(piece.getValue());
            if (!(item instanceof ItemArmor) || ((ItemArmor) item).armorType != piece.getKey()
                    || !SCALE_ARMOR.equals(item.getClass().getName())) {
                return SourceReadiness.unavailable(false, "the expected Ancient Beasts Scale armor could not be verified");
            }
        }
        return SourceReadiness.READY;
    }

    /** Read only after the logical server verifies readiness for this source. */
    public static ScaleCooldowns cooldowns() {
        try {
            Class<?> settings = settings();
            return ScaleCooldowns.verified(settings.getField("armorCooldownHurt").getInt(null),
                    settings.getField("armorCooldownClick").getInt(null));
        } catch (ReflectiveOperationException | LinkageError | RuntimeException failure) {
            return null;
        }
    }

    private static Class<?> settings() throws ClassNotFoundException {
        return Class.forName("com.unoriginal.beastslayer.config.BeastSlayerConfig", false,
                AncientBeastsSource.class.getClassLoader());
    }
}
