package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.integration.IntegrationMode;
import com.mahghuuuls.setworked.integration.IntegrationPolicy;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworks.client.TooltipRenderer;
import com.mahghuuuls.setworks.network.DisplaySnapshot;
import com.mahghuuuls.setworks.network.DisplayState;
import net.minecraft.util.text.TextFormatting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class ManagedTooltip {
    static final ManagedTooltip NO_PARENT = new ManagedTooltip(DisplaySnapshot.empty(), DisplayState.empty(),
            false, TooltipRenderer.RAW);

    enum Outcome {
        UNCHANGED, REPLACED, REPLACEMENT_UNAVAILABLE, SOURCE_UNPROVEN
    }

    private final DisplaySnapshot snapshot;
    private final DisplayState state;
    private final boolean shift;
    private final TooltipRenderer.Translator translator;

    ManagedTooltip(DisplaySnapshot snapshot, DisplayState state, boolean shift, TooltipRenderer.Translator translator) {
        this.snapshot = snapshot;
        this.state = state;
        this.shift = shift;
        this.translator = translator;
    }

    Outcome finish(List<String> lines, OwnedTooltipLines owned, IntegrationPolicy policy, boolean sourceMatches,
                   IntegrationSet set, String localizedDefault) {
        boolean authored = policy != null && policy.authoredReplacement();
        boolean authorized = sourceMatches && policy != null && policy.canRemoveOriginal();
        Outcome outcome = Outcome.UNCHANGED;
        if (authorized && policy.mode() == IntegrationMode.HIDE_ORIGINAL_ONLY) {
            outcome = owned != null && owned.remove(lines) ? Outcome.REPLACED : Outcome.SOURCE_UNPROVEN;
        } else if (authorized && state.allSatisfiedPieces().containsKey(set.setId())) {
            DisplaySnapshot display = localizedDefault != null && !authored
                    ? withDefaultDescription(set, localizedDefault) : snapshot;
            if (hasUsableReplacement(display, set)) {
                List<String> rendered = render(display, set);
                if (!rendered.isEmpty() && owned != null && owned.remove(lines)) {
                    lines.addAll(rendered);
                    return Outcome.REPLACED;
                }
                outcome = rendered.isEmpty() ? Outcome.REPLACEMENT_UNAVAILABLE : Outcome.SOURCE_UNPROVEN;
            } else {
                outcome = Outcome.REPLACEMENT_UNAVAILABLE;
            }
        }
        DisplaySnapshot authoredOnly = withoutDefaultMirrors(snapshot, set, policy);
        if (hasDisplayedBonus(authoredOnly, set)) {
            lines.addAll(render(authoredOnly, set));
        }
        return outcome;
    }

    void appendAdditive(List<String> lines, IntegrationPolicy policy, boolean qualifiedHover,
                        boolean currentEquipment, IntegrationSet set) {
        if (policy == null || !currentEquipment) {
            return;
        }
        boolean showMirrors = policy.mode() == IntegrationMode.INTEGRATED
                && policy.canRemoveOriginal() && qualifiedHover;
        List<DisplaySnapshot.BonusDisplay> visible = new ArrayList<>(snapshot.bonuses());
        visible.removeIf(bonus -> set.mirrors().containsKey(bonus.id()) && !policy.authoredMirror(set, bonus.id())
                && (!showMirrors || !hasVisibleDescription(bonus)));
        DisplaySnapshot display = new DisplaySnapshot(snapshot.sets(), visible);
        if (hasDisplayedBonus(display, set)) {
            lines.addAll(render(display, set));
        }
    }

    private boolean hasVisibleDescription(DisplaySnapshot.BonusDisplay bonus) {
        String visible = TextFormatting.getTextWithoutFormattingCodes(translator.translate(bonus.description()));
        return visible != null && !visible.trim().isEmpty();
    }

    private static DisplaySnapshot withoutDefaultMirrors(DisplaySnapshot snapshot, IntegrationSet set,
                                                          IntegrationPolicy policy) {
        List<DisplaySnapshot.BonusDisplay> filtered = null;
        for (DisplaySnapshot.BonusDisplay bonus : snapshot.bonuses()) {
            if (set.mirrors().containsKey(bonus.id()) && (policy == null || !policy.authoredMirror(set, bonus.id()))) {
                if (filtered == null) {
                    filtered = new ArrayList<>(snapshot.bonuses());
                }
                filtered.remove(bonus);
            }
        }
        return filtered == null ? snapshot : new DisplaySnapshot(snapshot.sets(), filtered);
    }

    static boolean hasMirror(DisplaySnapshot snapshot, IntegrationSet set) {
        for (DisplaySnapshot.BonusDisplay bonus : snapshot.bonuses()) {
            if (set.mirrors().containsKey(bonus.id()) && bonus.displayedUnder(set.setId())) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasDisplayedBonus(DisplaySnapshot snapshot, IntegrationSet set) {
        for (DisplaySnapshot.BonusDisplay bonus : snapshot.bonuses()) {
            if (bonus.displayedUnder(set.setId())) {
                return true;
            }
        }
        return false;
    }

    private DisplaySnapshot withDefaultDescription(IntegrationSet set, String description) {
        List<DisplaySnapshot.BonusDisplay> bonuses = snapshot.bonuses();
        for (int index = 0; index < bonuses.size(); index++) {
            DisplaySnapshot.BonusDisplay bonus = bonuses.get(index);
            if (bonus.id().equals(set.bonusId()) && bonus.description().equals(set.descriptionKey())) {
                List<DisplaySnapshot.BonusDisplay> updated = new ArrayList<>(bonuses);
                updated.set(index, new DisplaySnapshot.BonusDisplay(bonus.id(), description,
                        bonus.multiSet(), bonus.thresholds()));
                return new DisplaySnapshot(snapshot.sets(), updated);
            }
        }
        return snapshot;
    }

    private boolean hasUsableReplacement(DisplaySnapshot display, IntegrationSet set) {
        // The native contribution can only be withdrawn when the entire group can be shown.
        for (String id : set.mirrors().keySet()) {
            boolean visible = false;
            for (DisplaySnapshot.BonusDisplay bonus : display.bonuses()) {
                if (bonus.id().equals(id) && bonus.displayedUnder(set.setId())) {
                    visible = hasVisibleDescription(bonus);
                    break;
                }
            }
            if (!visible) {
                return false;
            }
        }
        return true;
    }

    private List<String> render(DisplaySnapshot selected, IntegrationSet set) {
        return TooltipRenderer.render(selected, state, Collections.singletonList(set.setId()), shift, translator);
    }
}
