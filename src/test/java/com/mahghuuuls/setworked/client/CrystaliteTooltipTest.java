package com.mahghuuuls.setworked.client;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrystaliteTooltipTest {
    private static final String RAW = "§9 +1 attribute.name.attribute.name.generic.blindness_resistance";

    @Test
    void removesOnlyTheSameUniqueUntranslatedFormatterLine() {
        String original = new String(RAW);
        List<String> tooltip = new ArrayList<>(Arrays.asList("Crystalite Helmet", original, "Native armor", "Authored lore"));
        OwnedTooltipLines captured = CrystaliteTooltip.rawLine(tooltip);
        assertNotNull(captured);
        assertTrue(captured.remove(tooltip));
        assertEquals(Arrays.asList("Crystalite Helmet", "Native armor", "Authored lore"), tooltip);

        tooltip.add(new String(RAW));
        assertFalse(captured.remove(tooltip));
        tooltip.add(original);
        assertFalse(captured.remove(tooltip));
        assertNull(CrystaliteTooltip.rawLine(tooltip));
        assertNull(CrystaliteTooltip.rawLine(Collections.singletonList("§9 +1 Blindness resistance")));
    }
}
