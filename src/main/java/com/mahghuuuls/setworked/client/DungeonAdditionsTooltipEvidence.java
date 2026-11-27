package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.dungeonadditions.DungeonAdditionsSource;
import net.minecraft.util.text.TextFormatting;

final class DungeonAdditionsTooltipEvidence {
    private static final String FLAME_LINE = TextFormatting.RED
            + "Full set gives Fire Resistance 1 and boosts AOE range by the Sword of Ambition.";
    private static final String FLAME_RESIDUAL = TextFormatting.RED
            + "Full set boosts AOE range by the Sword of Ambition.";
    private static final String DRAUGR_LINE = TextFormatting.GRAY
            + "Full set allows for a chance of strength to be given when taking damage, increasing that chance the lower your health is.";

    private DungeonAdditionsTooltipEvidence() {
    }

    static OwnedTooltipLines owned(IntegrationSet set, String line) {
        if (set == DungeonAdditionsSource.FLAME && FLAME_LINE.equals(line)) {
            return OwnedTooltipLines.withResidual(line, FLAME_RESIDUAL);
        }
        if (set == DungeonAdditionsSource.DRAUGR && DRAUGR_LINE.equals(line)) {
            return OwnedTooltipLines.withResidual(line, null);
        }
        return null;
    }
}
