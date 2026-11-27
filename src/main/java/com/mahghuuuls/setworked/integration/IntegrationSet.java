package com.mahghuuuls.setworked.integration;

import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The approved item IDs and presentation for one integrated set. */
public final class IntegrationSet {
    private final String source;
    private final String setId;
    private final Map<String, String> mirrors;
    private final int activationThreshold;
    private final boolean additiveHover;
    private final ResourceLocation accessory;
    private final Collection<ResourceLocation> itemIds;
    private final Map<EntityEquipmentSlot, ResourceLocation> items = new EnumMap<>(EntityEquipmentSlot.class);

    public IntegrationSet(String source, String setId, String bonusId, String descriptionKey,
                          String helmet, String chestplate, String leggings, String boots) {
        this(source, setId, Collections.singletonMap(bonusId, descriptionKey), helmet, chestplate, leggings, boots,
                null, false);
    }

    public IntegrationSet(String source, String setId, Map<String, String> mirrors,
                          String helmet, String chestplate, String leggings, String boots, String accessory,
                          boolean additiveHover) {
        this.source = source;
        this.setId = setId;
        this.mirrors = Collections.unmodifiableMap(new LinkedHashMap<>(mirrors));
        this.activationThreshold = 0;
        this.additiveHover = additiveHover;
        addArmor(EntityEquipmentSlot.HEAD, helmet);
        addArmor(EntityEquipmentSlot.CHEST, chestplate);
        addArmor(EntityEquipmentSlot.LEGS, leggings);
        addArmor(EntityEquipmentSlot.FEET, boots);
        List<ResourceLocation> ids = new ArrayList<>(items.values());
        this.accessory = accessory == null ? null : new ResourceLocation(source, accessory);
        if (this.accessory != null) {
            ids.add(this.accessory);
        }
        this.itemIds = Collections.unmodifiableList(ids);
    }

    public IntegrationSet(String source, String setId, String bonusId, String descriptionKey,
                          int activationThreshold, String... itemPaths) {
        this.source = source;
        this.setId = setId;
        this.mirrors = Collections.singletonMap(bonusId, descriptionKey);
        this.activationThreshold = activationThreshold;
        this.additiveHover = false;
        this.accessory = null;
        List<ResourceLocation> ids = new ArrayList<>(itemPaths.length);
        for (String path : itemPaths) {
            ids.add(new ResourceLocation(source, path));
        }
        this.itemIds = Collections.unmodifiableList(ids);
    }

    private void addArmor(EntityEquipmentSlot slot, String path) {
        if (path != null) {
            items.put(slot, new ResourceLocation(source, path));
        }
    }

    public Map<EntityEquipmentSlot, ResourceLocation> armor() {
        return Collections.unmodifiableMap(items);
    }

    public String source() {
        return source;
    }

    public String setId() {
        return setId;
    }

    public String bonusId() {
        return mirrors.keySet().iterator().next();
    }

    public Map<String, String> mirrors() {
        return mirrors;
    }

    public String titleKey() {
        return setId.replace(':', '.') + ".name";
    }

    public String descriptionKey() {
        return mirrors.get(bonusId());
    }

    public ResourceLocation item(EntityEquipmentSlot slot) {
        return items.get(slot);
    }

    public Collection<ResourceLocation> itemIds() {
        return itemIds;
    }

    public ResourceLocation accessory() {
        return accessory;
    }

    public boolean additiveHover() {
        return additiveHover;
    }

    public int activationThreshold() {
        return activationThreshold;
    }
}
