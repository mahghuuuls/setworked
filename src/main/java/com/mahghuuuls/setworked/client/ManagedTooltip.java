package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.integration.mocreatures.ScorpionSet;
import com.mahghuuuls.setworked.network.ModeMessage;
import com.mahghuuuls.setworks.client.TooltipRenderer;
import com.mahghuuuls.setworks.network.DisplaySnapshot;
import com.mahghuuuls.setworks.network.DisplayState;
import net.minecraft.util.text.TextFormatting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class ManagedTooltip {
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

    Outcome finish(List<String> lines, OwnedTooltipLines owned, ModeMessage policy, boolean sourceMatches,
                   ScorpionSet set) {
        boolean authored = policy != null && policy.authoredReplacement();
        DisplaySnapshot authoredOnly = authored ? snapshot : withoutMirror(snapshot, set);
        boolean mirrorEligible = policy != null && policy.mirrorEligible();
        DisplaySnapshot replacement = mirrorEligible ? snapshot : authoredOnly;
        boolean equipmentKnown = state.allSatisfiedPieces().containsKey(set.setId());
        boolean canReplace = sourceMatches && equipmentKnown && policy != null && policy.sourceEnabled()
                && (mirrorEligible || authored) && hasUsableReplacement(replacement, set);
        Outcome outcome = Outcome.UNCHANGED;
        if (canReplace) {
            List<String> rendered = render(replacement, set);
            if (!rendered.isEmpty() && owned != null && owned.remove(lines)) {
                lines.addAll(rendered);
                return Outcome.REPLACED;
            }
            outcome = rendered.isEmpty() ? Outcome.REPLACEMENT_UNAVAILABLE : Outcome.SOURCE_UNPROVEN;
        } else if (sourceMatches && mirrorEligible && equipmentKnown) {
            outcome = Outcome.REPLACEMENT_UNAVAILABLE;
        }

        if (hasAuthoredBonus(authoredOnly, set)) {
            lines.addAll(render(authoredOnly, set));
        }
        return outcome;
    }

    static DisplaySnapshot withoutMirror(DisplaySnapshot snapshot, ScorpionSet set) {
        List<DisplaySnapshot.BonusDisplay> bonuses = snapshot.bonuses();
        for (int index = 0; index < bonuses.size(); index++) {
            if (bonuses.get(index).id().equals(set.bonusId())) {
                List<DisplaySnapshot.BonusDisplay> filtered = new ArrayList<>(bonuses);
                filtered.remove(index);
                return new DisplaySnapshot(snapshot.sets(), filtered);
            }
        }
        return snapshot;
    }

    private static boolean hasAuthoredBonus(DisplaySnapshot snapshot, ScorpionSet set) {
        for (DisplaySnapshot.BonusDisplay bonus : snapshot.bonuses()) {
            if (bonus.displayedUnder(set.setId())) {
                return true;
            }
        }
        return false;
    }

    private boolean hasUsableReplacement(DisplaySnapshot selected, ScorpionSet set) {
        for (DisplaySnapshot.BonusDisplay bonus : selected.bonuses()) {
            if (bonus.displayedUnder(set.setId()) && bonus.id().equals(set.bonusId())) {
                String visible = TextFormatting.getTextWithoutFormattingCodes(translator.translate(bonus.description()));
                return visible != null && !visible.trim().isEmpty();
            }
        }
        return false;
    }

    private List<String> render(DisplaySnapshot selected, ScorpionSet set) {
        return TooltipRenderer.render(selected, state, Collections.singletonList(set.setId()), shift, translator);
    }
}
