package com.mahghuuuls.setworked.integration.cqr;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.SourceReadiness;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.io.IOException;

public final class CqrSource {
    public static final String MOD_ID = "cqrepoured";
    public static final String SPIDER_ARMOR = "team.cqr.cqrepoured.item.armor.ItemArmorSpider";
    public static final String BULL_ARMOR = "team.cqr.cqrepoured.item.armor.ItemArmorBull";
    public static final IntegrationSet SPIDER = armor("spider", "climb_and_jump");
    public static final IntegrationSet BULL = armor("bull", "sprint_speed");

    private static final HashCode VERIFIED_ARTIFACT = HashCode.fromString(
            "5b924094259574e291499a6416f4f4d12baeb264abac4c15b599155cc78ba9ea");
    private static final EntityEquipmentSlot[] ARMOR = {EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST,
            EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET};

    private final SourceReadiness installed;

    private CqrSource(SourceReadiness installed) {
        this.installed = installed;
    }

    private static IntegrationSet armor(String family, String effect) {
        String id = MOD_ID + "_" + family;
        return new IntegrationSet(MOD_ID, "setworked:" + id, "setworked:" + id + "_" + effect,
                "setworked." + id + "." + effect, "helmet_" + family, "chestplate_" + family,
                "leggings_" + family, "boots_" + family);
    }

    public static CqrSource open() {
        ModContainer mod = Loader.instance().getIndexedModList().get(MOD_ID);
        if (mod == null) {
            return new CqrSource(SourceReadiness.ABSENT);
        }
        try {
            if ("2.8.0B".equals(mod.getVersion())
                    && VERIFIED_ARTIFACT.equals(Files.asByteSource(mod.getSource()).hash(Hashing.sha256()))) {
                return new CqrSource(SourceReadiness.READY);
            }
        } catch (IOException | RuntimeException failure) {
            return new CqrSource(SourceReadiness.unavailable(false,
                    "the installed Chocolate Quest Repoured artifact could not be read"));
        }
        return new CqrSource(SourceReadiness.unavailable(false,
                "the installed Chocolate Quest Repoured artifact is outside the verified 2.8.0B profile"));
    }

    public boolean verifiedArtifact() {
        return installed.hasVerifiedEquipment();
    }

    public SourceReadiness readiness(IntegrationSet set) {
        if (!verifiedArtifact()) {
            return installed;
        }
        String expected = set == SPIDER ? SPIDER_ARMOR : BULL_ARMOR;
        for (EntityEquipmentSlot slot : ARMOR) {
            Item item = ForgeRegistries.ITEMS.getValue(set.item(slot));
            if (!(item instanceof ItemArmor) || ((ItemArmor) item).armorType != slot
                    || !expected.equals(item.getClass().getName())) {
                return SourceReadiness.unavailable(false, "the expected Chocolate Quest Repoured armor could not be verified");
            }
        }
        return installed;
    }
}
