package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.integration.IntegrationMode;
import com.mahghuuuls.setworked.integration.IntegrationPolicy;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.ancientbeasts.AncientBeastsSource;
import com.mahghuuuls.setworked.integration.ancientbeasts.ScaleCooldowns;
import com.mahghuuuls.setworks.client.TooltipRenderer;
import com.mahghuuuls.setworks.network.DisplaySnapshot;
import com.mahghuuuls.setworks.network.DisplayState;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TextFormatting;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

final class ManagedTooltip {
    private static final Pattern SET_COUNT = Pattern.compile(" \\(\\d+/\\d+\\)$");
    private static final Pattern BONUS_THRESHOLD = Pattern.compile("^\\(\\d+\\) ");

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
            Set<String> applicable = policy.presentation().applicableMirrors(set);
            display = withoutInapplicableMirrors(display, set, policy, applicable);
            if (hasUsableReplacement(display, set, applicable)) {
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
        List<String> rendered = additiveLines(policy, qualifiedHover, currentEquipment, set);
        if (!rendered.isEmpty()) {
            lines.addAll(rendered);
        }
    }

    void appendChestAdditive(List<String> lines, IntegrationPolicy policy, IntegrationSet set) {
        List<String> rendered = additiveLines(policy, true, true, set);
        if (rendered.isEmpty()) {
            return;
        }
        Set<String> existing = new HashSet<>();
        // Vanilla and HEI put the display name first, including a pack-authored item name.
        for (int index = 1; index < lines.size(); index++) {
            String signature = chestLineSignature(lines.get(index));
            if (!signature.isEmpty()) {
                existing.add(signature);
            }
        }
        if (hasCompetingChestLine(existing, rendered, set)) {
            // Keep the parent's independent bonuses when built-in absence cannot be established.
            rendered = new ArrayList<>(additiveLines(policy, false, true, set));
            rendered.removeIf(line -> existing.contains(chestLineSignature(line)));
            if (rendered.stream().noneMatch(line -> BONUS_THRESHOLD.matcher(plainText(line)).find())) {
                return;
            }
        }
        lines.addAll(rendered);
    }

    private List<String> additiveLines(IntegrationPolicy policy, boolean qualifiedHover,
                                       boolean currentEquipment, IntegrationSet set) {
        if (policy == null || !currentEquipment) {
            return Collections.emptyList();
        }
        boolean showMirrors = policy.mode() == IntegrationMode.INTEGRATED
                && policy.canRemoveOriginal() && qualifiedHover;
        List<DisplaySnapshot.BonusDisplay> visible = new ArrayList<>(snapshot.bonuses());
        visible.removeIf(bonus -> set.mirrors().containsKey(bonus.id()) && !policy.authoredMirror(set, bonus.id())
                && (!showMirrors || !hasVisibleDescription(bonus)));
        if (showMirrors && set == AncientBeastsSource.SCALE && policy.scaleCooldowns() != null) {
            visible.replaceAll(bonus -> withScaleCooldown(bonus, policy));
        }
        DisplaySnapshot display = new DisplaySnapshot(snapshot.sets(), visible);
        return hasDisplayedBonus(display, set) ? render(display, set) : Collections.emptyList();
    }

    private static DisplaySnapshot.BonusDisplay withScaleCooldown(DisplaySnapshot.BonusDisplay bonus,
                                                                  IntegrationPolicy policy) {
        IntegrationSet scale = AncientBeastsSource.SCALE;
        String defaultKey = scale.mirrors().get(bonus.id());
        if (defaultKey == null || !defaultKey.equals(bonus.description()) || policy.authoredMirror(scale, bonus.id())) {
            return bonus;
        }
        String cooldownKey = defaultKey + ".seconds";
        if (!I18n.hasKey(cooldownKey)) {
            return bonus;
        }
        ScaleCooldowns cooldowns = policy.scaleCooldowns();
        int ticks = AncientBeastsSource.HURT_MIRROR.equals(bonus.id()) ? cooldowns.hurtTicks() : cooldowns.interactionTicks();
        String seconds = BigDecimal.valueOf(ticks * 5L, 2).stripTrailingZeros().toPlainString();
        return new DisplaySnapshot.BonusDisplay(bonus.id(), I18n.format(cooldownKey, seconds),
                bonus.multiSet(), bonus.thresholds());
    }

    private boolean hasCompetingChestLine(Set<String> existing, List<String> rendered, IntegrationSet set) {
        if (existing.contains(plainText(translator.translate(set.titleKey())))) {
            return true;
        }
        for (String description : set.mirrors().values()) {
            if (existing.contains(plainText(translator.translate(description)))) {
                return true;
            }
        }
        for (String line : rendered) {
            if (existing.contains(chestLineSignature(line))) {
                return true;
            }
        }
        return false;
    }

    private static String chestLineSignature(String line) {
        String plain = plainText(line);
        return BONUS_THRESHOLD.matcher(SET_COUNT.matcher(plain).replaceFirst("")).replaceFirst("");
    }

    private static String plainText(String line) {
        String plain = TextFormatting.getTextWithoutFormattingCodes(line);
        return plain == null ? "" : plain.trim();
    }

    private boolean hasVisibleDescription(DisplaySnapshot.BonusDisplay bonus) {
        String visible = TextFormatting.getTextWithoutFormattingCodes(translator.translate(bonus.description()));
        return visible != null && !visible.trim().isEmpty();
    }

    private static DisplaySnapshot withoutDefaultMirrors(DisplaySnapshot snapshot, IntegrationSet set,
                                                          IntegrationPolicy policy) {
        return withoutInapplicableMirrors(snapshot, set, policy, Collections.emptySet());
    }

    private static DisplaySnapshot withoutInapplicableMirrors(DisplaySnapshot snapshot, IntegrationSet set,
                                                               IntegrationPolicy policy, Set<String> applicable) {
        if (applicable.containsAll(set.mirrors().keySet())) {
            return snapshot;
        }
        List<DisplaySnapshot.BonusDisplay> filtered = null;
        for (DisplaySnapshot.BonusDisplay bonus : snapshot.bonuses()) {
            if (set.mirrors().containsKey(bonus.id()) && !applicable.contains(bonus.id())
                    && (policy == null || !policy.authoredMirror(set, bonus.id()))) {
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

    private boolean hasUsableReplacement(DisplaySnapshot display, IntegrationSet set, Set<String> applicable) {
        // The native contribution can only be withdrawn when every applicable effect can be shown.
        for (String id : applicable) {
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
        return !applicable.isEmpty();
    }

    private List<String> render(DisplaySnapshot selected, IntegrationSet set) {
        return TooltipRenderer.render(selected, state, Collections.singletonList(set.setId()), shift, translator);
    }
}
