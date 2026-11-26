package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.integration.IntegrationMode;
import com.mahghuuuls.setworked.integration.IntegrationPolicy;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.aether.AetherSource;
import com.mahghuuuls.setworked.integration.SourcePresentation;
import com.mahghuuuls.setworked.integration.wizardry.JewelsSource;
import com.mahghuuuls.setworks.api.ThresholdMode;
import com.mahghuuuls.setworks.client.TooltipRenderer;
import com.mahghuuuls.setworks.network.DisplaySnapshot;
import com.mahghuuuls.setworks.network.DisplayState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CurrentDisplayStateTest {
    @Test
    void requiresBothCurrentDeliveriesAndDistinguishesZeroFromMissing() {
        CurrentDisplayState view = new CurrentDisplayState();
        Object oldConnection = new Object();
        Object current = new Object();
        String id = JewelsSource.SET.setId();
        DisplaySnapshot first = definition(id);
        DisplayState zero = new DisplayState(Collections.singletonMap(id, Collections.emptyList()), Collections.emptySet());
        view.acceptDefinition(oldConnection, oldConnection, first);
        view.acceptState(oldConnection, oldConnection, zero);
        assertEquals(0, view.matchedCount(oldConnection, first, zero, id));
        assertEquals(-1, view.matchedCount(current, first, zero, id));

        DisplaySnapshot second = definition(id);
        view.acceptDefinition(current, current, second);
        view.acceptState(current, oldConnection, zero);
        assertEquals(-1, view.matchedCount(current, second, zero, id));
        DisplayState missing = DisplayState.empty();
        view.acceptState(current, current, missing);
        assertEquals(-1, view.matchedCount(current, second, missing, id));

        view.acceptState(current, current, zero);
        view.disconnect(oldConnection);
        assertEquals(0, view.matchedCount(current, second, zero, id));
        assertEquals(-1, view.matchedCount(current, first, zero, id));
        assertEquals(-1, view.matchedCount(current, second, missing, id));

        DisplaySnapshot afterDiscovery = new DisplaySnapshot(second.sets(), Collections.emptyList());
        assertEquals(0, view.matchedCount(current, afterDiscovery, zero, id));
        view.disconnect(current);
        assertEquals(-1, view.matchedCount(current, second, zero, id));
    }

    @ParameterizedTest
    @EnumSource(value = IntegrationMode.class, names = {"INTEGRATED", "HIDE_ORIGINAL_ONLY"})
    void tooltipTransactionPreservesSourceUntilCurrentZeroIsAuthoritative(IntegrationMode mode) {
        String id = JewelsSource.SET.setId();
        DisplaySnapshot definition = definition(id);
        DisplaySnapshot.BonusDisplay mirror = new DisplaySnapshot.BonusDisplay(JewelsSource.SET.bonusId(),
                "Mirrored potency", false, Collections.singletonMap(id, 2));
        DisplaySnapshot.BonusDisplay authored = new DisplaySnapshot.BonusDisplay("fixture:jewels", "Authored Haste",
                false, Collections.singletonMap(id, 2));
        DisplaySnapshot snapshot = new DisplaySnapshot(definition.sets(), Arrays.asList(mirror, authored));
        DisplayState zero = new DisplayState(Collections.singletonMap(id, Collections.emptyList()), Collections.emptySet());
        IntegrationPolicy policy = new IntegrationPolicy(mode, SourcePresentation.STOCK, true, false);
        Object old = new Object();
        Object current = new Object();
        CurrentDisplayState view = new CurrentDisplayState();
        view.acceptDefinition(current, current, snapshot);
        view.acceptState(current, old, zero);

        String nativeHeading = "Jewels of Power (0 of 4)";
        OwnedTooltipLines owned = new OwnedTooltipLines(Collections.singletonList(nativeHeading), 0);
        ManagedTooltip tooltip = new ManagedTooltip(snapshot, zero, false, TooltipRenderer.RAW);
        List<String> lines = new ArrayList<>(Collections.singletonList(nativeHeading));
        assertEquals(ManagedTooltip.Outcome.UNCHANGED, tooltip.finish(lines, owned, policy,
                view.matchedCount(current, snapshot, zero, id) == owned.activeJewels(), JewelsSource.SET, null));
        assertTrue(lines.contains(nativeHeading));
        assertFalse(lines.stream().anyMatch(line -> line.contains("Mirrored potency")));

        view.acceptState(current, current, zero);
        lines = new ArrayList<>(Collections.singletonList(nativeHeading));
        assertEquals(ManagedTooltip.Outcome.REPLACED, tooltip.finish(lines, owned, policy,
                view.matchedCount(current, snapshot, zero, id) == owned.activeJewels(), JewelsSource.SET, null));
        assertFalse(lines.contains(nativeHeading));
        assertTrue(lines.stream().anyMatch(line -> line.contains("Authored Haste")));
        assertEquals(mode == IntegrationMode.INTEGRATED, lines.stream().anyMatch(line -> line.contains("Mirrored potency")));
    }

    @Test
    void additiveArmorRequiresCurrentDefinitionAndStateAndKeepsOriginalLines() {
        IntegrationSet set = AetherSource.GRAVITITE;
        String id = set.setId();
        List<DisplaySnapshot.BonusDisplay> bonuses = new ArrayList<>();
        set.mirrors().forEach((bonus, description) -> bonuses.add(new DisplaySnapshot.BonusDisplay(
                bonus, description, false, Collections.singletonMap(id, 5))));
        DisplaySnapshot first = new DisplaySnapshot(definition(id).sets(), bonuses);
        DisplaySnapshot updated = new DisplaySnapshot(definition(id).sets(), bonuses);
        DisplayState zero = new DisplayState(Collections.singletonMap(id, Collections.emptyList()),
                Collections.emptySet());
        Object current = new Object();
        Object old = new Object();
        CurrentDisplayState view = new CurrentDisplayState();
        view.acceptState(current, current, zero);
        assertEquals(-1, view.matchedCount(current, first, zero, id));
        view.acceptDefinition(current, current, first);
        view.acceptState(current, old, DisplayState.empty());
        assertEquals(0, view.matchedCount(current, first, zero, id));

        ManagedTooltip tooltip = new ManagedTooltip(first, zero, false, TooltipRenderer.RAW);
        List<String> original = Arrays.asList("Gravitite Helmet", "Independent armor line");
        List<String> lines = new ArrayList<>(original);
        IntegrationPolicy integrated = new IntegrationPolicy(IntegrationMode.INTEGRATED, SourcePresentation.STOCK,
                true, false);
        tooltip.appendAdditive(lines, integrated, false, true, set);
        assertEquals(original, lines);
        tooltip.appendAdditive(lines, integrated, true, false, set);
        assertEquals(original, lines);
        tooltip.appendAdditive(lines, integrated, true, true, set);
        assertEquals(original, lines.subList(0, original.size()));
        for (String description : set.mirrors().values()) {
            assertEquals(1, lines.stream().filter(line -> line.contains(description)).count());
        }

        view.acceptDefinition(current, current, updated);
        assertEquals(-1, view.matchedCount(current, updated, zero, id));
    }

    @Test
    void hideUsesAnAuthoredSecondMirrorWithoutLeakingTheBuiltInFirstMirror() {
        IntegrationSet set = AetherSource.GRAVITITE;
        String id = set.setId();
        List<DisplaySnapshot.BonusDisplay> bonuses = new ArrayList<>();
        set.mirrors().forEach((bonus, description) -> bonuses.add(new DisplaySnapshot.BonusDisplay(
                bonus, description, false, Collections.singletonMap(id, 5))));
        DisplaySnapshot snapshot = new DisplaySnapshot(definition(id).sets(), bonuses);
        DisplayState zero = new DisplayState(Collections.singletonMap(id, Collections.emptyList()),
                Collections.emptySet());
        ManagedTooltip tooltip = new ManagedTooltip(snapshot, zero, false, TooltipRenderer.RAW);
        List<String> lines = new ArrayList<>(Collections.singletonList("Source"));
        IntegrationPolicy hide = new IntegrationPolicy(IntegrationMode.HIDE_ORIGINAL_ONLY, SourcePresentation.STOCK,
                true, 2, 0);
        tooltip.appendAdditive(lines, hide, true, true, set);
        assertEquals("Source", lines.get(0));
        assertFalse(lines.stream().anyMatch(line -> line.contains(set.descriptionKey())));
        String authored = bonuses.get(1).description();
        assertTrue(lines.stream().anyMatch(line -> line.contains(authored)));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    void additiveArmorKeepsTheOtherMirrorWhenOneIsHidden(int hiddenIndex) {
        IntegrationSet set = AetherSource.GRAVITITE;
        String id = set.setId();
        List<DisplaySnapshot.BonusDisplay> bonuses = new ArrayList<>();
        set.mirrors().forEach((bonus, description) -> bonuses.add(new DisplaySnapshot.BonusDisplay(
                bonus, description, false, Collections.singletonMap(id, 5))));
        DisplaySnapshot.BonusDisplay hidden = bonuses.remove(hiddenIndex);
        DisplaySnapshot.BonusDisplay remaining = bonuses.get(0);
        bonuses.add(new DisplaySnapshot.BonusDisplay("fixture:gravitite", "Authored Haste", false,
                Collections.singletonMap(id, 5)));
        DisplaySnapshot snapshot = new DisplaySnapshot(definition(id).sets(), bonuses);
        DisplayState zero = new DisplayState(Collections.singletonMap(id, Collections.emptyList()),
                Collections.emptySet());
        ManagedTooltip tooltip = new ManagedTooltip(snapshot, zero, false, TooltipRenderer.RAW);
        IntegrationPolicy integrated = new IntegrationPolicy(IntegrationMode.INTEGRATED, SourcePresentation.STOCK,
                true, false);
        List<String> lines = new ArrayList<>(Collections.singletonList("Source"));
        tooltip.appendAdditive(lines, integrated, true, true, set);
        assertEquals("Source", lines.get(0));
        assertEquals(1, lines.stream().filter(line -> line.contains(remaining.description())).count());
        assertFalse(lines.stream().anyMatch(line -> line.contains(hidden.description())));
        assertEquals(1, lines.stream().filter(line -> line.contains("Authored Haste")).count());
    }

    private static DisplaySnapshot definition(String id) {
        return new DisplaySnapshot(Collections.singletonList(new DisplaySnapshot.SetDisplay(id, "Jewels",
                ThresholdMode.CUMULATIVE, Collections.emptyList())), Collections.emptyList());
    }
}
