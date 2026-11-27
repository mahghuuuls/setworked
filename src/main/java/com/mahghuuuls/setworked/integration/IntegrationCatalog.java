package com.mahghuuuls.setworked.integration;

import com.mahghuuuls.setworked.integration.aether.AetherSource;
import com.mahghuuuls.setworked.integration.ancientbeasts.AncientBeastsSource;
import com.mahghuuuls.setworked.integration.betterend.BetterEndSource;
import com.mahghuuuls.setworked.integration.cqr.CqrSource;
import com.mahghuuuls.setworked.integration.dungeonadditions.DungeonAdditionsSource;
import com.mahghuuuls.setworked.integration.endexpansion.EndExpansionSource;
import com.mahghuuuls.setworked.integration.mocreatures.ScorpionSet;
import com.mahghuuuls.setworked.integration.shipwrecks.ShipwrecksSource;
import com.mahghuuuls.setworked.integration.stygian.StygianSource;
import com.mahghuuuls.setworked.integration.wizardry.JewelsSource;
import com.mahghuuuls.setworked.integration.wizardry.WizardrySource;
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
        sets.addAll(WizardrySource.BATTLEMAGE_SETS);
        sets.add(JewelsSource.SET);
        sets.add(AetherSource.NEPTUNE);
        sets.add(AetherSource.GRAVITITE);
        sets.add(AetherSource.PHOENIX);
        sets.add(AetherSource.OBSIDIAN);
        sets.add(AetherSource.VALKYRIE);
        sets.add(CqrSource.SPIDER);
        sets.add(CqrSource.BULL);
        sets.add(CqrSource.SLIME);
        sets.add(CqrSource.TURTLE);
        sets.add(EndExpansionSource.DARK);
        sets.add(EndExpansionSource.LAMENTED);
        sets.add(EndExpansionSource.ENDFALL);
        sets.add(EndExpansionSource.CORDIUM);
        sets.add(BetterEndSource.CRYSTALITE);
        sets.add(AncientBeastsSource.SCALE);
        sets.add(DungeonAdditionsSource.FLAME);
        sets.add(DungeonAdditionsSource.DRAUGR);
        sets.add(ShipwrecksSource.DIVING_SUIT);
        sets.add(StygianSource.LUNAR);
        ALL = Collections.unmodifiableList(sets);

        for (IntegrationSet set : ALL) {
            if (SETS.put(set.setId(), set) != null) {
                throw new IllegalStateException("Duplicate integration ID for " + set.setId());
            }
            for (String mirror : set.mirrors().keySet()) {
                if (BONUSES.put(mirror, set) != null) {
                    throw new IllegalStateException("Duplicate integration bonus " + mirror);
                }
            }
            for (ResourceLocation item : set.itemIds()) {
                if (ITEMS.put(item, set) != null) {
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
