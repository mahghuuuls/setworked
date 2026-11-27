package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.ancientbeasts.AncientBeastsSource;
import com.mahghuuuls.setworked.integration.cqr.CqrSource;
import com.mahghuuuls.setworked.integration.dungeonadditions.DungeonAdditionsSource;
import com.mahghuuuls.setworked.integration.mocreatures.ScorpionSet;
import com.mahghuuuls.setworked.integration.IntegrationMode;
import com.mahghuuuls.setworked.integration.IntegrationPolicy;
import com.mahghuuuls.setworked.integration.SourcePresentation;
import com.mahghuuuls.setworked.integration.wizardry.WizardrySource;
import com.mahghuuuls.setworks.api.ThresholdMode;
import com.mahghuuuls.setworks.client.TooltipRenderer;
import com.mahghuuuls.setworks.network.DisplaySnapshot;
import com.mahghuuuls.setworks.network.DisplayState;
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

class ManagedTooltipTest {
    private static final IntegrationSet EARTH = ScorpionSet.EARTH;
    private static final String WITNESS = "Unrelated tooltip line";
    private static final IntegrationPolicy INTEGRATED = new IntegrationPolicy(IntegrationMode.INTEGRATED, SourcePresentation.STOCK, true, false);
    private static final DisplaySnapshot.SetDisplay SET = new DisplaySnapshot.SetDisplay(EARTH.setId(), "Earth",
            ThresholdMode.CUMULATIVE, Collections.emptyList());
    private static final DisplayState UNEQUIPPED = new DisplayState(
            Collections.singletonMap(EARTH.setId(), Collections.emptyList()), Collections.emptySet());

    private final String heading = new String("Set Bonus:");
    private final String speed = new String(" Permanent Speed II");

    @Test
    void usesActualParentRenderOnlyAfterOwnershipAndReadiness() {
        ManagedTooltip tooltip = tooltip(UNEQUIPPED, bonus(EARTH.bonusId(), "Permanent Speed II"));
        List<String> lines = nativeLines();
        assertEquals(ManagedTooltip.Outcome.REPLACED, tooltip.finish(lines, owned(), INTEGRATED, true, EARTH, null));
        assertEquals(Arrays.asList(WITNESS, "", "\u00a76Earth (0/0)", "\u00a77(4) Permanent Speed II"), lines);
    }

    @Test
    void nativeCaptureOnlyTrustsTheTwoActualAppendArguments() {
        SourceCapture.Capture capture = new SourceCapture.Capture(null, nativeLines(), null);
        capture.record(heading);
        capture.record(speed);
        OwnedTooltipLines owned = capture.ownedPair();
        assertNotNull(owned);

        List<String> editedByAnotherContributor = new ArrayList<>(Arrays.asList(
                new String(heading), new String(speed), WITNESS));
        ManagedTooltip tooltip = tooltip(UNEQUIPPED, bonus(EARTH.bonusId(), "Permanent Speed II"),
                bonus("fixture:authored", "Authored bonus"));
        assertEquals(ManagedTooltip.Outcome.SOURCE_UNPROVEN,
                tooltip.finish(editedByAnotherContributor, owned, INTEGRATED, true, EARTH, null));
        assertEquals(nativeLines(), editedByAnotherContributor.subList(0, 3));
        assertTrue(editedByAnotherContributor.contains("\u00a77(4) Authored bonus"));
        assertFalse(editedByAnotherContributor.contains("\u00a77(4) Permanent Speed II"));
    }

    @Test
    void preservesNativeTextWhenReplacementIsMissingOrBlank() {
        List<String> missing = nativeLines();
        assertEquals(ManagedTooltip.Outcome.REPLACEMENT_UNAVAILABLE,
                tooltip(UNEQUIPPED).finish(missing, owned(), INTEGRATED, true, EARTH, null));
        assertEquals(nativeLines(), missing);

        List<String> blank = nativeLines();
        assertEquals(ManagedTooltip.Outcome.REPLACEMENT_UNAVAILABLE,
                tooltip(UNEQUIPPED, bonus(EARTH.bonusId(), "\u00a7a  ")).finish(blank, owned(), INTEGRATED, true, EARTH, null));
        assertEquals(nativeLines(), blank);
    }

    @Test
    void waitsForBothTheModeAndParentEquipmentSnapshots() {
        for (IntegrationPolicy policy : Arrays.asList(null, new IntegrationPolicy(IntegrationMode.INTEGRATED, SourcePresentation.UNAVAILABLE, false, false), new IntegrationPolicy(IntegrationMode.DISABLED, SourcePresentation.STOCK, false, false))) {
            List<String> lines = nativeLines();
            ManagedTooltip tooltip = tooltip(UNEQUIPPED, bonus(EARTH.bonusId(), "Permanent Speed II"));
            assertEquals(ManagedTooltip.Outcome.UNCHANGED, tooltip.finish(lines, owned(), policy, true, EARTH, null));
            assertEquals(nativeLines(), lines);
        }
        List<String> beforeEquipmentSync = nativeLines();
        ManagedTooltip tooltip = tooltip(DisplayState.empty(), bonus(EARTH.bonusId(), "Permanent Speed II"));
        assertEquals(ManagedTooltip.Outcome.UNCHANGED,
                tooltip.finish(beforeEquipmentSync, owned(), INTEGRATED, true, EARTH, null));
        assertEquals(nativeLines(), beforeEquipmentSync);
    }

    @Test
    void hideOnlyNeedsAuthoritativeModeAndSourceOwnershipButNoParentPresentation() {
        IntegrationPolicy hide = new IntegrationPolicy(IntegrationMode.HIDE_ORIGINAL_ONLY, SourcePresentation.STOCK, true, false);
        List<String> lines = nativeLines();
        assertEquals(ManagedTooltip.Outcome.REPLACED,
                ManagedTooltip.NO_PARENT.finish(lines, owned(), hide, true, EARTH, null));
        assertEquals(Collections.singletonList(WITNESS), lines);

        List<String> unsafe = nativeLines();
        assertEquals(ManagedTooltip.Outcome.SOURCE_UNPROVEN,
                ManagedTooltip.NO_PARENT.finish(unsafe, null, hide, true, EARTH, null));
        assertEquals(nativeLines(), unsafe);

        List<String> sourceOff = nativeLines();
        IntegrationPolicy off = new IntegrationPolicy(IntegrationMode.HIDE_ORIGINAL_ONLY, SourcePresentation.UNAVAILABLE, true, false);
        assertEquals(ManagedTooltip.Outcome.UNCHANGED,
                ManagedTooltip.NO_PARENT.finish(sourceOff, owned(), off, true, EARTH, null));
        assertEquals(nativeLines(), sourceOff);
    }

    @Test
    void hideOnlyLetsAnAuthoredBonusUseTheStableSetWithoutAnEmptyBlock() {
        IntegrationPolicy hide = new IntegrationPolicy(IntegrationMode.HIDE_ORIGINAL_ONLY, SourcePresentation.STOCK, true, true);
        List<String> lines = nativeLines();
        ManagedTooltip tooltip = tooltip(UNEQUIPPED, bonus(EARTH.bonusId(), "Authored replacement"));
        assertEquals(ManagedTooltip.Outcome.REPLACED, tooltip.finish(lines, owned(), hide, true, EARTH, null));
        assertFalse(lines.contains(heading));
        assertTrue(lines.contains("\u00a77(4) Authored replacement"));
    }

    @Test
    void appliesProviderTextOnlyToTheUntouchedDefaultMirror() {
        IntegrationSet sage = WizardrySource.SAGE_NEUTRAL;
        DisplaySnapshot.SetDisplay set = new DisplaySnapshot.SetDisplay(sage.setId(), "Sage",
                ThresholdMode.CUMULATIVE, Collections.emptyList());
        DisplayState state = new DisplayState(Collections.singletonMap(sage.setId(), Collections.emptyList()),
                Collections.emptySet());
        String providerText = "+32 nonmatching spell efficiency points";
        for (String current : Arrays.asList(sage.descriptionKey(), "Edited Sage text")) {
            DisplaySnapshot.BonusDisplay bonus = new DisplaySnapshot.BonusDisplay(sage.bonusId(), current, false,
                    Collections.singletonMap(sage.setId(), 4));
            ManagedTooltip tooltip = new ManagedTooltip(new DisplaySnapshot(Collections.singletonList(set),
                    Collections.singletonList(bonus)), state, false, TooltipRenderer.RAW);
            List<String> lines = nativeLines();
            IntegrationPolicy policy = new IntegrationPolicy(IntegrationMode.INTEGRATED,
                    SourcePresentation.JAWMS_SAGE, true, false);
            assertEquals(ManagedTooltip.Outcome.REPLACED,
                    tooltip.finish(lines, owned(), policy, true, sage, providerText));
            assertTrue(lines.contains("\u00a77(4) " + (current.equals(sage.descriptionKey()) ? providerText : current)));
        }
    }

    @Test
    void keepsCapturedWarlockTextUntilThisConnectionSuppliesPolicy() {
        IntegrationSet warlock = WizardrySource.WARLOCK_NEUTRAL;
        List<String> names = Arrays.asList("head", "chest", "legs", "feet");
        List<DisplaySnapshot.PieceDisplay> pieces = new ArrayList<>();
        for (String name : names) {
            pieces.add(new DisplaySnapshot.PieceDisplay(name, Collections.emptyList()));
        }
        DisplaySnapshot.SetDisplay set = new DisplaySnapshot.SetDisplay(warlock.setId(), "Neutral Warlock Armor",
                ThresholdMode.CUMULATIVE, pieces);
        DisplaySnapshot.BonusDisplay mirror = new DisplaySnapshot.BonusDisplay(warlock.bonusId(),
                warlock.descriptionKey(), false, Collections.singletonMap(warlock.setId(), 4));
        DisplaySnapshot cached = new DisplaySnapshot(Collections.singletonList(set), Collections.singletonList(mirror));
        DisplayState equipped = new DisplayState(Collections.singletonMap(warlock.setId(), names),
                Collections.singleton(warlock.bonusId()));
        ManagedTooltip tooltip = new ManagedTooltip(cached, equipped, false, TooltipRenderer.RAW);

        String nativeHeading = new String("§bFull set:");
        String nativeBonus = new String("§b+15% Spell Potency");
        List<String> original = Arrays.asList(nativeHeading, nativeBonus, WITNESS);
        List<String> lines = new ArrayList<>(original);
        SourceCapture.Capture capture = new SourceCapture.Capture(null, lines, warlock);
        capture.record(nativeHeading);
        capture.record(nativeBonus);
        OwnedTooltipLines owned = capture.ownedPair();
        assertNotNull(owned);
        assertEquals(ManagedTooltip.Outcome.UNCHANGED, tooltip.finish(lines, owned, null, true, warlock, null));
        assertEquals(original, lines);

        String hostDescription = "+27.5 percentage points of potency";
        IntegrationPolicy current = new IntegrationPolicy(IntegrationMode.INTEGRATED,
                SourcePresentation.ANCIENT_WARLOCK, true, false, 0.275f);
        assertEquals(ManagedTooltip.Outcome.REPLACED,
                tooltip.finish(lines, owned, current, true, warlock, hostDescription));
        assertEquals(Arrays.asList(WITNESS, "", "§6Neutral Warlock Armor (4/4)",
                "§a(4) " + hostDescription), lines);
    }

    @Test
    void lunarRequiresTheCapturedPinnedTranslationAndLeavesOtherLore() {
        String source = new String("\u00a7bFull set give Resistance III during the night.");
        OwnedTooltipLines lunar = StygianTooltipEvidence.owned(source);
        assertNotNull(lunar);
        List<String> tooltip = new ArrayList<>(Arrays.asList(source, WITNESS));
        assertTrue(lunar.remove(tooltip));
        assertEquals(Collections.singletonList(WITNESS), tooltip);
        List<String> foreignCopy = new ArrayList<>(Arrays.asList(source, WITNESS, new String(source)));
        assertFalse(lunar.remove(foreignCopy));
        assertEquals(Arrays.asList(source, WITNESS, source), foreignCopy);
        assertNull(StygianTooltipEvidence.owned(source + " Extra lore"));
    }

    @Test
    void flameMetalConsumesTheOwnedCombinedLine() {
        String source = new String("\u00a7cFull set gives Fire Resistance 1 and boosts AOE range by the Sword of Ambition.");
        OwnedTooltipLines flame = DungeonAdditionsTooltipEvidence.owned(DungeonAdditionsSource.FLAME, source);
        assertNotNull(flame);
        List<String> joined = new ArrayList<>(Arrays.asList(WITNESS, source, "Independent attribute"));
        assertTrue(flame.remove(joined));
        assertEquals(Arrays.asList(WITNESS, "Independent attribute"), joined);

        List<String> ambiguous = new ArrayList<>(Arrays.asList(source, WITNESS, new String(source)));
        assertFalse(flame.remove(ambiguous));
        assertEquals(Arrays.asList(source, WITNESS, source), ambiguous);
        assertNull(DungeonAdditionsTooltipEvidence.owned(DungeonAdditionsSource.FLAME, source + " Extra lore"));
        assertNull(DungeonAdditionsTooltipEvidence.owned(DungeonAdditionsSource.DRAUGR, source));
    }

    @Test
    void flameMetalUsesOnlyTheApplicableNativeGroupAndKeepsAuthoredFire() {
        IntegrationSet flame = DungeonAdditionsSource.FLAME;
        String source = new String("\u00a7cFull set gives Fire Resistance 1 and boosts AOE range by the Sword of Ambition.");
        OwnedTooltipLines owned = DungeonAdditionsTooltipEvidence.owned(flame, source);
        DisplaySnapshot.SetDisplay set = new DisplaySnapshot.SetDisplay(flame.setId(), "Flame Metal",
                ThresholdMode.CUMULATIVE, Collections.emptyList());
        DisplayState state = new DisplayState(Collections.singletonMap(flame.setId(), Collections.emptyList()),
                Collections.emptySet());
        DisplaySnapshot.BonusDisplay fire = new DisplaySnapshot.BonusDisplay(flame.bonusId(), "Fire line",
                false, Collections.singletonMap(flame.setId(), 4));
        DisplaySnapshot.BonusDisplay range = new DisplaySnapshot.BonusDisplay(DungeonAdditionsSource.FLAME_AMBITION_RANGE,
                "Range line", false, Collections.singletonMap(flame.setId(), 4));
        IntegrationPolicy rangeOnly = new IntegrationPolicy(IntegrationMode.INTEGRATED,
                SourcePresentation.FLAME_AMBITION_ONLY, true, false);
        IntegrationPolicy authoredFire = new IntegrationPolicy(IntegrationMode.INTEGRATED,
                SourcePresentation.FLAME_AMBITION_ONLY, true, 1, 0);

        ManagedTooltip both = new ManagedTooltip(
                new DisplaySnapshot(Collections.singletonList(set), Arrays.asList(fire, range)),
                state, false, TooltipRenderer.RAW);
        List<String> lines = new ArrayList<>(Arrays.asList(source, WITNESS));
        assertEquals(ManagedTooltip.Outcome.REPLACED, both.finish(lines, owned, rangeOnly, true, flame, null));
        assertEquals(Arrays.asList(WITNESS, "", "\u00a76Flame Metal (0/0)", "\u00a77(4) Range line"), lines);

        lines = new ArrayList<>(Arrays.asList(source, WITNESS));
        assertEquals(ManagedTooltip.Outcome.REPLACED, both.finish(lines, owned, authoredFire, true, flame, null));
        assertEquals(Arrays.asList(WITNESS, "", "\u00a76Flame Metal (0/0)", "\u00a77(4) Fire line",
                "\u00a77(4) Range line"), lines);

        ManagedTooltip missingRange = new ManagedTooltip(
                new DisplaySnapshot(Collections.singletonList(set), Collections.singletonList(fire)),
                state, false, TooltipRenderer.RAW);
        lines = new ArrayList<>(Arrays.asList(source, WITNESS));
        assertEquals(ManagedTooltip.Outcome.REPLACEMENT_UNAVAILABLE,
                missingRange.finish(lines, owned, authoredFire, true, flame, null));
        assertEquals(Arrays.asList(source, WITNESS, "", "\u00a76Flame Metal (0/0)", "\u00a77(4) Fire line"), lines);

        ManagedTooltip missingFire = new ManagedTooltip(
                new DisplaySnapshot(Collections.singletonList(set), Collections.singletonList(range)),
                state, false, TooltipRenderer.RAW);
        lines = new ArrayList<>(Arrays.asList(source, WITNESS));
        assertEquals(ManagedTooltip.Outcome.REPLACEMENT_UNAVAILABLE,
                missingFire.finish(lines, owned, INTEGRATED, true, flame, null));
        assertEquals(Arrays.asList(source, WITNESS), lines);
    }

    @Test
    void scaleKeepsTheVisibleAdditiveMirrorWhenItsSiblingIsMissingOrBlank() {
        IntegrationSet scale = AncientBeastsSource.SCALE;
        List<String> ids = new ArrayList<>(scale.mirrors().keySet());
        DisplaySnapshot.SetDisplay definition = new DisplaySnapshot.SetDisplay(scale.setId(), "Scale Armor",
                ThresholdMode.CUMULATIVE, Collections.emptyList());
        DisplaySnapshot.BonusDisplay hurt = new DisplaySnapshot.BonusDisplay(ids.get(0), "Hurt tornadoes",
                false, Collections.singletonMap(scale.setId(), 2));
        DisplaySnapshot.BonusDisplay blank = new DisplaySnapshot.BonusDisplay(ids.get(1), "\u00a7c ",
                false, Collections.singletonMap(scale.setId(), 2));
        DisplayState state = new DisplayState(Collections.singletonMap(scale.setId(), Arrays.asList("head", "chest")),
                Collections.emptySet());

        for (List<DisplaySnapshot.BonusDisplay> bonuses : Arrays.asList(Collections.singletonList(hurt),
                Arrays.asList(hurt, blank))) {
            ManagedTooltip tooltip = new ManagedTooltip(
                    new DisplaySnapshot(Collections.singletonList(definition), bonuses), state, false, TooltipRenderer.RAW);
            List<String> lines = new ArrayList<>(Collections.singletonList(WITNESS));
            tooltip.appendAdditive(lines, INTEGRATED, false, true, scale);
            assertEquals(Collections.singletonList(WITNESS), lines);
            tooltip.appendAdditive(lines, INTEGRATED, true, true, scale);
            assertEquals(WITNESS, lines.get(0));
            assertEquals(4, lines.size());
            assertTrue(lines.get(3).endsWith("Hurt tornadoes"));
        }
    }

    @Test
    void chestAdditivePreservesCompetingLinesAndAllowsUnrelatedLore() {
        IntegrationSet scale = AncientBeastsSource.SCALE;
        DisplaySnapshot.SetDisplay definition = new DisplaySnapshot.SetDisplay(scale.setId(), "Scale Armor",
                ThresholdMode.CUMULATIVE, Collections.emptyList());
        DisplaySnapshot.BonusDisplay bonus = new DisplaySnapshot.BonusDisplay(scale.bonusId(), "Hurt tornadoes",
                false, Collections.singletonMap(scale.setId(), 2));
        DisplayState state = new DisplayState(Collections.singletonMap(scale.setId(), Collections.emptyList()),
                Collections.emptySet());
        ManagedTooltip tooltip = new ManagedTooltip(new DisplaySnapshot(Collections.singletonList(definition),
                Collections.singletonList(bonus)), state, false, TooltipRenderer.RAW);

        for (String peer : Arrays.asList("§bScale Armor (2/2)", "§b(8) Hurt tornadoes")) {
            List<String> original = Arrays.asList(WITNESS, peer);
            List<String> lines = new ArrayList<>(original);
            tooltip.appendChestAdditive(lines, INTEGRATED, scale);
            assertEquals(original, lines);
        }

        List<String> withLore = new ArrayList<>(Arrays.asList(WITNESS, "§dFiled for the armor museum"));
        tooltip.appendChestAdditive(withLore, INTEGRATED, scale);
        assertEquals(Arrays.asList(WITNESS, "§dFiled for the armor museum", "", "§6Scale Armor (0/0)",
                "§7(2) Hurt tornadoes"), withLore);

        List<String> renamedStack = new ArrayList<>(Collections.singletonList("§oScale Armor"));
        tooltip.appendChestAdditive(renamedStack, INTEGRATED, scale);
        assertEquals(Arrays.asList("§oScale Armor", "", "§6Scale Armor (0/0)", "§7(2) Hurt tornadoes"),
                renamedStack);
    }

    @Test
    void chestCompetitionKeepsAnIndependentAuthoredBonusInBothApplicableModes() {
        IntegrationSet scale = AncientBeastsSource.SCALE;
        DisplaySnapshot.SetDisplay definition = new DisplaySnapshot.SetDisplay(scale.setId(), "Scale Armor",
                ThresholdMode.CUMULATIVE, Collections.emptyList());
        DisplaySnapshot.BonusDisplay mirror = new DisplaySnapshot.BonusDisplay(scale.bonusId(), "Hurt tornadoes",
                false, Collections.singletonMap(scale.setId(), 2));
        DisplaySnapshot.BonusDisplay authored = new DisplaySnapshot.BonusDisplay("fixture:authored_haste",
                "Authored Haste", false, Collections.singletonMap(scale.setId(), 2));
        DisplayState state = new DisplayState(Collections.singletonMap(scale.setId(), Collections.emptyList()),
                Collections.emptySet());
        ManagedTooltip tooltip = new ManagedTooltip(new DisplaySnapshot(Collections.singletonList(definition),
                Arrays.asList(mirror, authored)), state, false, TooltipRenderer.RAW);
        List<String> original = Arrays.asList("Desert Robes", "§bScale Armor (1/2)", "§b(2) Hurt tornadoes",
                "§dFiled for the armor museum");
        for (IntegrationMode mode : Arrays.asList(IntegrationMode.INTEGRATED, IntegrationMode.HIDE_ORIGINAL_ONLY)) {
            List<String> lines = new ArrayList<>(original);
            IntegrationPolicy policy = new IntegrationPolicy(mode, SourcePresentation.STOCK, true, false);
            tooltip.appendChestAdditive(lines, policy, scale);
            assertEquals(original, lines.subList(0, 4));
            assertEquals(Arrays.asList("", "§7(2) Authored Haste"), lines.subList(4, lines.size()));
        }
    }

    @Test
    void sourceGroupReplacesOnlyWhenAllNativeMirrorsCanBeRendered() {
        IntegrationSet turtle = CqrSource.TURTLE;
        DisplaySnapshot.SetDisplay set = new DisplaySnapshot.SetDisplay(turtle.setId(), "Tortoiseshell",
                ThresholdMode.CUMULATIVE, Collections.emptyList());
        DisplayState state = new DisplayState(Collections.singletonMap(turtle.setId(), Collections.emptyList()),
                Collections.emptySet());
        List<String> ids = new ArrayList<>(turtle.mirrors().keySet());
        DisplaySnapshot.BonusDisplay periodic = new DisplaySnapshot.BonusDisplay(ids.get(0), "Periodic healing",
                false, Collections.singletonMap(turtle.setId(), 4));
        DisplaySnapshot.BonusDisplay emergency = new DisplaySnapshot.BonusDisplay(ids.get(1), "Emergency recovery",
                false, Collections.singletonMap(turtle.setId(), 4));
        DisplaySnapshot.BonusDisplay blank = new DisplaySnapshot.BonusDisplay(ids.get(1), "\u00a7c ",
                false, Collections.singletonMap(turtle.setId(), 4));
        String source = new String("Mixed native lore");
        OwnedTooltipLines owned = OwnedTooltipLines.withResidual(source, "Independent protection");
        for (List<DisplaySnapshot.BonusDisplay> missing : Arrays.asList(Collections.singletonList(periodic),
                Collections.singletonList(emergency), Arrays.asList(periodic, blank))) {
            ManagedTooltip tooltip = new ManagedTooltip(new DisplaySnapshot(Collections.singletonList(set), missing),
                    state, false, TooltipRenderer.RAW);
            List<String> lines = new ArrayList<>(Arrays.asList(source, WITNESS));
            assertEquals(ManagedTooltip.Outcome.REPLACEMENT_UNAVAILABLE,
                    tooltip.finish(lines, owned, INTEGRATED, true, turtle, null));
            assertEquals(Arrays.asList(source, WITNESS), lines);
        }
        ManagedTooltip tooltip = new ManagedTooltip(
                new DisplaySnapshot(Collections.singletonList(set), Arrays.asList(periodic, emergency)),
                state, false, TooltipRenderer.RAW);
        List<String> lines = new ArrayList<>(Arrays.asList(source, WITNESS));
        assertEquals(ManagedTooltip.Outcome.REPLACED, tooltip.finish(lines, owned, INTEGRATED, true, turtle, null));
        assertEquals(Arrays.asList("Independent protection", WITNESS, "", "\u00a76Tortoiseshell (0/0)",
                "\u00a77(4) Periodic healing", "\u00a77(4) Emergency recovery"), lines);
    }

    @Test
    void preservesAuthoredMemberWithoutLeakingItsDefaultSiblingWhenOwnershipFails() {
        IntegrationSet turtle = CqrSource.TURTLE;
        DisplaySnapshot.SetDisplay set = new DisplaySnapshot.SetDisplay(turtle.setId(), "Tortoiseshell",
                ThresholdMode.CUMULATIVE, Collections.emptyList());
        DisplayState state = new DisplayState(Collections.singletonMap(turtle.setId(), Collections.emptyList()),
                Collections.emptySet());
        List<String> ids = new ArrayList<>(turtle.mirrors().keySet());
        DisplaySnapshot.BonusDisplay periodic = new DisplaySnapshot.BonusDisplay(ids.get(0), "Periodic healing",
                false, Collections.singletonMap(turtle.setId(), 4));
        DisplaySnapshot.BonusDisplay authored = new DisplaySnapshot.BonusDisplay(ids.get(1), "Pack recovery",
                false, Collections.singletonMap(turtle.setId(), 4));
        IntegrationPolicy policy = new IntegrationPolicy(IntegrationMode.INTEGRATED,
                SourcePresentation.STOCK, true, 2, 0);
        ManagedTooltip tooltip = new ManagedTooltip(new DisplaySnapshot(Collections.singletonList(set),
                Arrays.asList(periodic, authored)), state, false, TooltipRenderer.RAW);
        List<String> lines = new ArrayList<>(Collections.singletonList("Altered native lore"));
        assertEquals(ManagedTooltip.Outcome.SOURCE_UNPROVEN, tooltip.finish(lines, null, policy, true, turtle, null));
        assertEquals(Arrays.asList("Altered native lore", "", "\u00a76Tortoiseshell (0/0)",
                "\u00a77(4) Pack recovery"), lines);
    }

    private ManagedTooltip tooltip(DisplayState state, DisplaySnapshot.BonusDisplay... bonuses) {
        DisplaySnapshot snapshot = new DisplaySnapshot(Collections.singletonList(SET), Arrays.asList(bonuses));
        return new ManagedTooltip(snapshot, state, false, TooltipRenderer.RAW);
    }

    private static DisplaySnapshot.BonusDisplay bonus(String id, String description) {
        return new DisplaySnapshot.BonusDisplay(id, description, false, Collections.singletonMap(EARTH.setId(), 4));
    }

    private OwnedTooltipLines owned() {
        return new OwnedTooltipLines(heading, speed);
    }

    private List<String> nativeLines() {
        return new ArrayList<>(Arrays.asList(heading, speed, WITNESS));
    }
}
