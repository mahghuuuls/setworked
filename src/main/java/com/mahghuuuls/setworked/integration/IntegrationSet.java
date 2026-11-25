package com.mahghuuuls.setworked.integration;

import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.ResourceLocation;

import java.util.EnumMap;
import java.util.Map;

/** The approved item IDs and presentation for one integrated armor set. */
public final class IntegrationSet {
    private final String source;
    private final String setId;
    private final String bonusId;
    private final String descriptionKey;
    private final Map<EntityEquipmentSlot, ResourceLocation> items = new EnumMap<>(EntityEquipmentSlot.class);

    public IntegrationSet(String source, String setId, String bonusId, String descriptionKey,
                          String helmet, String chestplate, String leggings, String boots) {
        this.source = source;
        this.setId = setId;
        this.bonusId = bonusId;
        this.descriptionKey = descriptionKey;
        items.put(EntityEquipmentSlot.HEAD, new ResourceLocation(source, helmet));
        items.put(EntityEquipmentSlot.CHEST, new ResourceLocation(source, chestplate));
        items.put(EntityEquipmentSlot.LEGS, new ResourceLocation(source, leggings));
        items.put(EntityEquipmentSlot.FEET, new ResourceLocation(source, boots));
    }

    public String source() {
        return source;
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
        return descriptionKey;
    }

    public ResourceLocation item(EntityEquipmentSlot slot) {
        return items.get(slot);
    }
}
