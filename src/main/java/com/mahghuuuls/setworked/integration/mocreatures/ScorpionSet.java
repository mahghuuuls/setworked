package com.mahghuuuls.setworked.integration.mocreatures;

import com.mahghuuuls.setworked.integration.IntegrationSet;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class ScorpionSet {
    public static final String SOURCE = "mocreatures";
    public static final String ARMOR_CLASS = "drzhark.mocreatures.item.MoCItemArmor";
    private static final String ID_PREFIX = "setworked:mocreatures_scorpion_";
    public static final IntegrationSet EARTH = variant("earth", "dirt", "earth_speed", 1);
    public static final IntegrationSet FROST = variant("frost", "frost", "frost_resistance", 2);
    public static final IntegrationSet FIRE = variant("fire", "nether", "fire_resistance", 3);
    public static final IntegrationSet DARK = variant("dark", "cave", "dark_night_vision", 4);
    public static final IntegrationSet UNDEAD = variant("undead", "undead", "undead_strength", 5);

    public static final List<IntegrationSet> ALL =
            Collections.unmodifiableList(Arrays.asList(EARTH, FROST, FIRE, DARK, UNDEAD));

    private ScorpionSet() {
    }

    private static IntegrationSet variant(String name, String suffix, String bonus, int tooltipNumber) {
        return new IntegrationSet(SOURCE, ID_PREFIX + name, ID_PREFIX + bonus, "info.mocreatures.setbonusscorp" + tooltipNumber,
                "scorphelmet" + suffix, "scorpplate" + suffix, "scorplegs" + suffix, "scorpboots" + suffix);
    }
}
