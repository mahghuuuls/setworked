package com.mahghuuuls.setworked.compat.setworks;

import com.mahghuuuls.setworked.Tags;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworks.SetworksMod;
import com.mahghuuuls.setworks.api.BonusBuilder;
import com.mahghuuuls.setworks.api.DefinitionSource;
import com.mahghuuuls.setworks.api.ItemFilter;
import com.mahghuuuls.setworks.api.RegistrationResult;
import com.mahghuuuls.setworks.api.SetBuilder;
import com.mahghuuuls.setworks.api.SetworksApi;
import com.mahghuuuls.setworks.api.definition.BonusDefinition;
import com.mahghuuuls.setworks.api.definition.PieceDefinition;
import com.mahghuuuls.setworks.api.definition.SetDefinition;
import com.mahghuuuls.setworks.core.definition.FrozenDefinitions;
import net.minecraft.inventory.EntityEquipmentSlot;

public final class SetworksBridge {
    private static final DefinitionSource OWNER = DefinitionSource.mod(Tags.MOD_ID);

    private SetworksBridge() {
    }

    public static RegistrationResult register(IntegrationSet set, boolean mirror) {
        RegistrationResult result = SetworksApi.registerSet(equipment(set), OWNER);
        if (!result.isOk() || !mirror) {
            return result;
        }
        return SetworksApi.registerBonus(mirrorBonus(set), OWNER);
    }

    static BonusDefinition mirrorBonus(IntegrationSet set) {
        return BonusBuilder.bonus(set.bonusId())
                .requiresAll(set.setId())
                .description(set.descriptionKey())
                .condition("setworked:source_owned", (player, context) -> false)
                .conditionInterval(Integer.MAX_VALUE)
                .build();
    }

    public static boolean eligible(IntegrationSet set) {
        SetDefinition effective = definitions().set(set.setId());
        SetDefinition expected = equipment(set);
        if (effective == null || effective.thresholdMode() != expected.thresholdMode()
                || effective.pieces().size() != expected.pieces().size()) {
            return false;
        }

        for (PieceDefinition piece : expected.pieces()) {
            PieceDefinition actual = effective.piece(piece.name());
            if (actual == null || !actual.locations().equals(piece.locations())
                    || !actual.alternatives().equals(piece.alternatives())) {
                return false;
            }
        }
        return true;
    }

    public static boolean isAuthoredReplacement(IntegrationSet set) {
        FrozenDefinitions.Entry<BonusDefinition> entry = definitions().bonusEntry(set.bonusId());
        return entry != null && entry.enabled() && !OWNER.equals(entry.source());
    }

    private static FrozenDefinitions definitions() {
        return SetworksMod.runtime().registry().definitions();
    }

    static SetDefinition equipment(IntegrationSet set) {
        return SetBuilder.set(set.setId()).displayName(set.titleKey()).armor(
                ItemFilter.item(set.item(EntityEquipmentSlot.HEAD).toString()),
                ItemFilter.item(set.item(EntityEquipmentSlot.CHEST).toString()),
                ItemFilter.item(set.item(EntityEquipmentSlot.LEGS).toString()),
                ItemFilter.item(set.item(EntityEquipmentSlot.FEET).toString())).build();
    }
}
