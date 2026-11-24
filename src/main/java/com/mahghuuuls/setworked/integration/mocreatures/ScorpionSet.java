package com.mahghuuuls.setworked.integration.mocreatures;

import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.ResourceLocation;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ScorpionSet {
    public static final String SOURCE = "mocreatures";
    public static final String ARMOR_CLASS = "drzhark.mocreatures.item.MoCItemArmor";
    private static final String ID_PREFIX = "setworked:mocreatures_scorpion_";
    public static final ScorpionSet EARTH = new ScorpionSet("earth", "dirt", "earth_speed", 1);
    public static final ScorpionSet FROST = new ScorpionSet("frost", "frost", "frost_resistance", 2);
    public static final ScorpionSet FIRE = new ScorpionSet("fire", "nether", "fire_resistance", 3);
    public static final ScorpionSet DARK = new ScorpionSet("dark", "cave", "dark_night_vision", 4);
    public static final ScorpionSet UNDEAD = new ScorpionSet("undead", "undead", "undead_strength", 5);

    public static final List<ScorpionSet> ALL =
            Collections.unmodifiableList(Arrays.asList(EARTH, FROST, FIRE, DARK, UNDEAD));

    private static final Map<ResourceLocation, ScorpionSet> BY_ITEM = new HashMap<>();
    private static final Map<String, ScorpionSet> BY_ID = new HashMap<>();
    private static final Map<String, ScorpionSet> BY_BONUS = new HashMap<>();

    static {
        for (ScorpionSet set : ALL) {
            BY_ID.put(set.setId, set);
            BY_BONUS.put(set.bonusId, set);
            for (ResourceLocation item : set.items.values()) {
                BY_ITEM.put(item, set);
            }
        }
    }

    private final Map<EntityEquipmentSlot, ResourceLocation> items = new EnumMap<>(EntityEquipmentSlot.class);
    private final String setId;
    private final String bonusId;
    private final String description;

    private ScorpionSet(String variant, String suffix, String bonus, int tooltipNumber) {
        setId = ID_PREFIX + variant;
        bonusId = ID_PREFIX + bonus;
        description = "info.mocreatures.setbonusscorp" + tooltipNumber;
        items.put(EntityEquipmentSlot.HEAD, new ResourceLocation(SOURCE, "scorphelmet" + suffix));
        items.put(EntityEquipmentSlot.CHEST, new ResourceLocation(SOURCE, "scorpplate" + suffix));
        items.put(EntityEquipmentSlot.LEGS, new ResourceLocation(SOURCE, "scorplegs" + suffix));
        items.put(EntityEquipmentSlot.FEET, new ResourceLocation(SOURCE, "scorpboots" + suffix));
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
        return items.get(slot);
    }

    public static boolean isSetId(String id) {
        return BY_ID.containsKey(id);
    }

    public static ScorpionSet forSet(String id) {
        return BY_ID.get(id);
    }

    public static ScorpionSet forBonus(String id) {
        return BY_BONUS.get(id);
    }

    public static ScorpionSet forItem(ResourceLocation id) {
        return BY_ITEM.get(id);
    }
}
