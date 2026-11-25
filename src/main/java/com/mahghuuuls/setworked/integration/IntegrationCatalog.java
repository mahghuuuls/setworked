package com.mahghuuuls.setworked.integration;

import com.mahghuuuls.setworked.integration.mocreatures.ScorpionSet;
import com.mahghuuuls.setworked.integration.wizardry.WizardrySource;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class IntegrationCatalog {
    public static final List<IntegrationSet> ALL;
    private static final Map<String, IntegrationSet> SETS = new HashMap<>();
    private static final Map<String, IntegrationSet> BONUSES = new HashMap<>();
    private static final Map<ResourceLocation, IntegrationSet> ITEMS = new HashMap<>();

    static {
        List<IntegrationSet> sets = new ArrayList<>(ScorpionSet.ALL);
        sets.addAll(WizardrySource.SAGE_SETS);
        sets.addAll(WizardrySource.WARLOCK_SETS);
        ALL = Collections.unmodifiableList(sets);

        for (IntegrationSet set : ALL) {
            if (SETS.put(set.setId(), set) != null || BONUSES.put(set.bonusId(), set) != null) {
                throw new IllegalStateException("Duplicate integration ID for " + set.setId());
            }
            for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
                ResourceLocation item = set.item(slot);
                if (item != null && ITEMS.put(item, set) != null) {
                    throw new IllegalStateException("Duplicate integration item " + item);
                }
            }
        }
    }

    private IntegrationCatalog() {
    }

    public static IntegrationSet forSet(String id) {
        return SETS.get(id);
    }

    public static IntegrationSet forBonus(String id) {
        return BONUSES.get(id);
    }

    public static IntegrationSet forItem(ResourceLocation item) {
        return ITEMS.get(item);
    }
}
