package com.mahghuuuls.setworked.integration;

import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** The approved item IDs and presentation for one integrated set. */
public final class IntegrationSet {
    private final String source;
    private final String setId;
    private final String bonusId;
    private final String descriptionKey;
    private final int activationThreshold;
    private final Collection<ResourceLocation> itemIds;
    private final Map<EntityEquipmentSlot, ResourceLocation> items = new EnumMap<>(EntityEquipmentSlot.class);

    public IntegrationSet(String source, String setId, String bonusId, String descriptionKey,
                          String helmet, String chestplate, String leggings, String boots) {
        this.source = source;
        this.setId = setId;
        this.bonusId = bonusId;
        this.descriptionKey = descriptionKey;
        this.activationThreshold = 0;
        items.put(EntityEquipmentSlot.HEAD, new ResourceLocation(source, helmet));
        items.put(EntityEquipmentSlot.CHEST, new ResourceLocation(source, chestplate));
        items.put(EntityEquipmentSlot.LEGS, new ResourceLocation(source, leggings));
        items.put(EntityEquipmentSlot.FEET, new ResourceLocation(source, boots));
        this.itemIds = Collections.unmodifiableCollection(items.values());
    }

    public IntegrationSet(String source, String setId, String bonusId, String descriptionKey,
                          int activationThreshold, String... itemPaths) {
        this.source = source;
        this.setId = setId;
        this.bonusId = bonusId;
        this.descriptionKey = descriptionKey;
        this.activationThreshold = activationThreshold;
        List<ResourceLocation> ids = new ArrayList<>(itemPaths.length);
        for (String path : itemPaths) {
            ids.add(new ResourceLocation(source, path));
        }
        this.itemIds = Collections.unmodifiableList(ids);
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

    public Collection<ResourceLocation> itemIds() {
        return itemIds;
    }

    public int activationThreshold() {
        return activationThreshold;
    }
}
