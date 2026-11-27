package com.mahghuuuls.setworked.compat.setworks;

import com.mahghuuuls.setworked.integration.IntegrationCatalog;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworks.api.ItemFilter;
import com.mahghuuuls.setworks.api.definition.BonusDefinition;
import com.mahghuuuls.setworks.api.definition.PieceDefinition;
import com.mahghuuuls.setworks.api.definition.SetDefinition;
import net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EndExpansionEquipmentTest {
    @Test
    void contractsUseTheirExactSourceItemsAndThresholds() throws IOException {
        Properties english = new Properties();
        try (InputStream translations = getClass().getResourceAsStream("/assets/setworked/lang/en_us.lang")) {
            english.load(translations);
        }

        verify(english, "dark", "dark", 2, "clear_corrupted");
        verify(english, "lamented", "lamented", 2, "recovery");
        verify(english, "endfall", "endfall", 4, "speed_and_jump");
        verify(english, "cordium", "amber", 4, "haste", "glowing");
    }

    private static void verify(Properties english, String setName, String itemFamily, int count, String... effects) {
        String id = "setworked:ee_" + setName;
        IntegrationSet set = IntegrationCatalog.forSet(id);
        assertNotNull(set);
        assertTrue(english.containsKey(set.titleKey()));
        assertEquals(count, set.itemIds().size());
        assertEquals(effects.length, set.mirrors().size());
        for (String effect : effects) {
            String mirrorId = id + "_" + effect;
            assertSame(set, IntegrationCatalog.forBonus(mirrorId));
            assertTrue(english.containsKey(set.mirrors().get(mirrorId)));
        }

        SetDefinition definition = SetworksBridge.equipment(set);
        assertEquals(count, definition.pieces().size());
        String[] slots = {"head", "chest", "legs", "feet"};
        String[] parts = {"helmet", "chestplate", "leggings", "boots"};
        for (int index = 0; index < count; index++) {
            String slot = slots[index];
            String item = "ee:" + itemFamily + "_" + parts[index];
            PieceDefinition piece = definition.piece(slot);
            assertSame(set, IntegrationCatalog.forItem(new ResourceLocation(item)));
            assertEquals(Collections.singletonList(slot), piece.locations());
            assertEquals(Collections.singletonList(ItemFilter.item(item)), piece.alternatives());
        }
        BonusDefinition mirror = SetworksBridge.mirrorBonus(set);
        assertEquals(count, mirror.requirementFor(id).effectiveThreshold(definition));
        assertTrue(mirror.effects().isEmpty());
    }
}
