package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.integration.IntegrationMode;
import com.mahghuuuls.setworked.integration.IntegrationPolicy;
import com.mahghuuuls.setworked.integration.SourcePresentation;
import com.mahghuuuls.setworked.integration.wizardry.JewelsSource;
import com.mahghuuuls.setworks.api.ThresholdMode;
import com.mahghuuuls.setworks.client.TooltipRenderer;
import com.mahghuuuls.setworks.network.DisplaySnapshot;
import com.mahghuuuls.setworks.network.DisplayState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JewelsDisplayStateTest {
    @Test
    void requiresBothCurrentDeliveriesAndDistinguishesZeroFromMissing() {
        JewelsDisplayState view = new JewelsDisplayState();
        Object oldConnection = new Object();
        Object current = new Object();
        String id = JewelsSource.SET.setId();
        DisplaySnapshot first = definition(id);
        DisplayState zero = new DisplayState(Collections.singletonMap(id, Collections.emptyList()), Collections.emptySet());
        view.acceptDefinition(oldConnection, oldConnection, first);
        view.acceptState(oldConnection, oldConnection, zero);
        assertEquals(0, view.matchedCount(oldConnection, first, zero));
        assertEquals(-1, view.matchedCount(current, first, zero));

        DisplaySnapshot second = definition(id);
        view.acceptDefinition(current, current, second);
        view.acceptState(current, oldConnection, zero);
        assertEquals(-1, view.matchedCount(current, second, zero));
        DisplayState missing = DisplayState.empty();
        view.acceptState(current, current, missing);
        assertEquals(-1, view.matchedCount(current, second, missing));

        view.acceptState(current, current, zero);
        view.disconnect(oldConnection);
        assertEquals(0, view.matchedCount(current, second, zero));
        assertEquals(-1, view.matchedCount(current, first, zero));
        assertEquals(-1, view.matchedCount(current, second, missing));

        DisplaySnapshot afterDiscovery = new DisplaySnapshot(second.sets(), Collections.emptyList());
        assertEquals(0, view.matchedCount(current, afterDiscovery, zero));
        view.disconnect(current);
        assertEquals(-1, view.matchedCount(current, second, zero));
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
        JewelsDisplayState view = new JewelsDisplayState();
        view.acceptDefinition(current, current, snapshot);
        view.acceptState(current, old, zero);

        String nativeHeading = "Jewels of Power (0 of 4)";
        OwnedTooltipLines owned = new OwnedTooltipLines(Collections.singletonList(nativeHeading), 0);
        ManagedTooltip tooltip = new ManagedTooltip(snapshot, zero, false, TooltipRenderer.RAW);
        List<String> lines = new ArrayList<>(Collections.singletonList(nativeHeading));
        assertEquals(ManagedTooltip.Outcome.UNCHANGED, tooltip.finish(lines, owned, policy,
                view.matchedCount(current, snapshot, zero) == owned.activeJewels(), JewelsSource.SET, null));
        assertTrue(lines.contains(nativeHeading));
        assertFalse(lines.stream().anyMatch(line -> line.contains("Mirrored potency")));

        view.acceptState(current, current, zero);
        lines = new ArrayList<>(Collections.singletonList(nativeHeading));
        assertEquals(ManagedTooltip.Outcome.REPLACED, tooltip.finish(lines, owned, policy,
                view.matchedCount(current, snapshot, zero) == owned.activeJewels(), JewelsSource.SET, null));
        assertFalse(lines.contains(nativeHeading));
        assertTrue(lines.stream().anyMatch(line -> line.contains("Authored Haste")));
        assertEquals(mode == IntegrationMode.INTEGRATED, lines.stream().anyMatch(line -> line.contains("Mirrored potency")));
    }

    private static DisplaySnapshot definition(String id) {
        return new DisplaySnapshot(Collections.singletonList(new DisplaySnapshot.SetDisplay(id, "Jewels",
                ThresholdMode.CUMULATIVE, Collections.emptyList())), Collections.emptyList());
    }
}
