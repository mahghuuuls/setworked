package com.mahghuuuls.setworked.client;

import com.google.common.collect.ImmutableMap;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.endexpansion.EndExpansionSource;
import net.minecraft.util.text.TextFormatting;

import java.util.Map;

final class EndExpansionTooltipEvidence {
    private static final Map<IntegrationSet, String> SOURCE_LINES = ImmutableMap.of(
            EndExpansionSource.DARK, "Full Set Bonus ignores any Red Rage Effects",
            EndExpansionSource.LAMENTED,
            "Full Set Bonus: When taken damage and below half health, by chance you are given Regeneration and Speed",
            EndExpansionSource.ENDFALL, "Full Set gives Speed I, Jump Boost I",
            // The 1.3 language file declares this description without the prefix used by translateDesc.
            EndExpansionSource.CORDIUM, "ee.desc.amber_desc");

    private EndExpansionTooltipEvidence() {
    }

    static OwnedTooltipLines owned(IntegrationSet set, String line) {
        String expected = SOURCE_LINES.get(set);
        return expected != null && (TextFormatting.LIGHT_PURPLE + expected).equals(line)
                ? OwnedTooltipLines.withResidual(line, null) : null;
    }
}
