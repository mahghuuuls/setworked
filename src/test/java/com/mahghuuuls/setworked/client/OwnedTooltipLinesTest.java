package com.mahghuuuls.setworked.client;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OwnedTooltipLinesTest {
    private final String heading = new String("Set Bonus:");
    private final String bonus = new String(" Permanent Speed II");
    private final OwnedTooltipLines owned = new OwnedTooltipLines(heading, bonus);

    @Test
    void removesOnlyTheProvenPair() {
        List<String> tooltip = lines("Item", heading, bonus, "Witness");
        assertTrue(owned.remove(tooltip));
        assertEquals(lines("Item", "Witness"), tooltip);
    }

    @Test
    void equalStringsDoNotSupplyOrigin() {
        List<String> tooltip = lines("Item", new String(heading), new String(bonus), "Witness");
        List<String> before = new ArrayList<>(tooltip);
        assertFalse(owned.remove(tooltip));
        assertEquals(before, tooltip);
    }

    @Test
    void duplicatedTextMakesRemovalAmbiguous() {
        List<String> tooltip = lines(heading, bonus, "Witness", new String(heading), new String(bonus));
        List<String> before = new ArrayList<>(tooltip);
        assertFalse(owned.remove(tooltip));
        assertEquals(before, tooltip);
    }

    @Test
    void neverDeletesHalfOfTheContribution() {
        List<String> tooltip = lines("Item", heading, "Inserted line", bonus);
        List<String> before = new ArrayList<>(tooltip);
        assertFalse(owned.remove(tooltip));
        assertEquals(before, tooltip);
    }

    @Test
    void removesAdvancedJewelsGroupWithTwoIdenticalRingNames() {
        String firstRing = new String("Ring of Power");
        String secondRing = new String("Ring of Power");
        OwnedTooltipLines group = new OwnedTooltipLines(lines(heading, bonus, firstRing, secondRing), 2);
        List<String> tooltip = lines("Independent effect", heading, bonus, firstRing, secondRing, "Item ID");
        assertEquals(2, group.activeJewels());
        assertTrue(group.remove(tooltip));
        assertEquals(lines("Independent effect", "Item ID"), tooltip);

        tooltip = lines(heading, bonus, firstRing, "Inserted", secondRing, "Item ID");
        List<String> before = new ArrayList<>(tooltip);
        assertFalse(group.remove(tooltip));
        assertEquals(before, tooltip);
    }

    @Test
    void preservesSharedPromptInPlace() {
        String prompt = new String("Hold the modifier for details");
        OwnedTooltipLines group = OwnedTooltipLines.withResidual(prompt, prompt);
        List<String> tooltip = lines("Item", prompt, "Independent attribute");
        assertTrue(group.remove(tooltip));
        assertEquals(lines("Item", prompt, "Independent attribute"), tooltip);
    }

    @Test
    void preservesStyledFlavorOnlyAfterUniqueSourceProof() {
        String flavor = "\u00a79Native flavor.";
        String full = new String(flavor + " Full set description.");
        OwnedTooltipLines group = OwnedTooltipLines.withResidual(full, flavor);
        List<String> tooltip = lines("Item", full, "Independent attribute");
        assertTrue(group.remove(tooltip));
        assertEquals(lines("Item", flavor, "Independent attribute"), tooltip);

        String copy = new String(full);
        tooltip = lines("Item", full, copy, "Independent attribute");
        assertFalse(group.remove(tooltip));
        assertEquals(lines("Item", full, copy, "Independent attribute"), tooltip);
    }

    private static List<String> lines(String... values) {
        return new ArrayList<>(Arrays.asList(values));
    }
}
