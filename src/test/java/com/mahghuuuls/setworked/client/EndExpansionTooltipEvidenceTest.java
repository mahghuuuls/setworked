package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.integration.endexpansion.EndExpansionSource;
import net.minecraft.util.text.TextFormatting;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EndExpansionTooltipEvidenceTest {
    @Test
    void onlyRemovesTheUniqueCapturedCordiumOccurrence() {
        String source = TextFormatting.LIGHT_PURPLE + "ee.desc.amber_desc";
        OwnedTooltipLines evidence = EndExpansionTooltipEvidence.owned(EndExpansionSource.CORDIUM, source);
        assertNotNull(evidence);
        List<String> lines = new ArrayList<>(Arrays.asList("Item name", source, "Item attributes", "Pack lore"));
        assertTrue(evidence.remove(lines));
        assertEquals(Arrays.asList("Item name", "Item attributes", "Pack lore"), lines);
        List<String> duplicate = new ArrayList<>(Arrays.asList(source, "Pack lore", new String(source)));
        assertFalse(evidence.remove(duplicate));
        assertEquals(3, duplicate.size());
        assertNull(EndExpansionTooltipEvidence.owned(EndExpansionSource.DARK, source));
        assertNull(EndExpansionTooltipEvidence.owned(EndExpansionSource.CORDIUM, source + " Extra lore"));
    }
}
