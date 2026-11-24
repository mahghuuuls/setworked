package com.mahghuuuls.setworked.integration.mocreatures;

import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.ResourceLocation;

import java.util.Collections;
import java.util.List;

public final class ScorpionSet {
    public static final String SOURCE = "mocreatures";
    public static final String ARMOR_CLASS = "drzhark.mocreatures.item.MoCItemArmor";
    public static final ScorpionSet EARTH = new ScorpionSet("earth", "dirt", "speed", 1);
    public static final List<ScorpionSet> ALL = Collections.singletonList(EARTH);
    private static final EntityEquipmentSlot[] SLOTS = {
            EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET
    };

    private final ResourceLocation[] items;
    private final String setId;
    private final String bonusId;
    private final String description;

    private ScorpionSet(String variant, String suffix, String effect, int tooltipNumber) {
        setId = "setworked:mocreatures_scorpion_" + variant;
        bonusId = setId + "_" + effect;
        description = "info.mocreatures.setbonusscorp" + tooltipNumber;
        items = new ResourceLocation[] {
                new ResourceLocation(SOURCE, "scorphelmet" + suffix),
                new ResourceLocation(SOURCE, "scorpplate" + suffix),
                new ResourceLocation(SOURCE, "scorplegs" + suffix),
                new ResourceLocation(SOURCE, "scorpboots" + suffix)
        };
    }

    public String setId() {
        return setId;
    }

    public String bonusId() {
        return bonusId;
    }

    public String titleKey() {
        return setId.replace(':', '.') + ".name";
    }

    public String descriptionKey() {
        return description;
    }

    public ResourceLocation item(EntityEquipmentSlot slot) {
        for (int index = 0; index < SLOTS.length; index++) {
            if (SLOTS[index] == slot) {
                return items[index];
            }
        }
        throw new IllegalArgumentException("Not an armor slot: " + slot);
    }

    public static boolean isSetId(String id) {
        for (ScorpionSet set : ALL) {
            if (set.setId.equals(id)) {
                return true;
            }
        }
        return false;
    }

    public static ScorpionSet forItem(ResourceLocation id) {
        for (ScorpionSet set : ALL) {
            for (ResourceLocation item : set.items) {
                if (item.equals(id)) {
                    return set;
                }
            }
        }
        return null;
    }
}
