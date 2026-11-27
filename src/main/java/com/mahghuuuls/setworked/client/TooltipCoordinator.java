package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.client.wizardry.JawmsDisplayRules;
import com.mahghuuuls.setworked.client.wizardry.WarlockDescription;
import com.mahghuuuls.setworked.integration.IntegrationMode;
import com.mahghuuuls.setworked.integration.IntegrationPolicy;
import com.mahghuuuls.setworked.integration.SkipLog;
import com.mahghuuuls.setworked.integration.IntegrationCatalog;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.SourcePresentation;
import com.mahghuuuls.setworked.integration.wizardry.JewelsSource;
import com.mahghuuuls.setworks.client.ClientConfig;
import com.mahghuuuls.setworks.client.ClientStore;
import com.mahghuuuls.setworks.client.TooltipRenderer;
import com.mahghuuuls.setworks.network.DisplaySnapshot;
import com.mahghuuuls.setworks.network.DisplayState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TooltipCoordinator {
    public static final TooltipCoordinator INSTANCE = new TooltipCoordinator();

    private final SkipLog diagnostics = new SkipLog();
    private final ThreadLocal<RenderRequest> pending = new ThreadLocal<>();

    private TooltipCoordinator() {
    }

    public List<String> renderUnmanaged(DisplaySnapshot snapshot, DisplayState state, List<String> setIds,
                                        boolean shift, TooltipRenderer.Translator translator,
                                        ItemTooltipEvent event) {
        List<IntegrationSet> managed = null;
        List<String> unmanaged = setIds;
        for (String id : setIds) {
            IntegrationSet set = IntegrationCatalog.forSet(id);
            if (set != null && manages(snapshot, set)) {
                if (managed == null) {
                    managed = new ArrayList<>();
                    unmanaged = new ArrayList<>(setIds);
                }
                managed.add(set);
                unmanaged.remove(id);
            }
        }
        if (managed != null) {
            pending.set(new RenderRequest(event, new ManagedTooltip(snapshot, state, shift, translator), managed));
        }
        if (unmanaged.isEmpty()) {
            return Collections.emptyList();
        }
        return TooltipRenderer.render(withoutUnmanagedMirrors(snapshot, unmanaged), state, unmanaged, shift, translator);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void finishTooltip(ItemTooltipEvent event) {
        RenderRequest request = pending.get();
        pending.remove();
        List<String> lines = event.getToolTip();
        ItemStack stack = event.getItemStack();
        IntegrationSet source = IntegrationCatalog.forItem(stack.getItem().getRegistryName());
        IntegrationPolicy sourcePolicy = source == null ? null : ClientHooks.policy(source);
        boolean showParent = ClientConfig.showTooltips();
        boolean usesJawms = sourcePolicy != null && sourcePolicy.presentation().isJawmsSage();
        boolean mismatchedSageProfile = usesJawms && !ClientHooks.verifiedSageTooltipSource(sourcePolicy.presentation());
        JawmsDisplayRules rules = usesJawms && !mismatchedSageProfile ? ClientHooks.jawmsRules() : null;
        String skipReason = mismatchedSageProfile
                ? "check that the local Wizardry and addons match the server's Sage profile"
                : rules == null ? null : rules.skipReason(source, stack, event.getEntityPlayer());
        boolean providerReady = !usesJawms || (rules != null && skipReason == null);
        if (skipReason != null && sourcePolicy.canRemoveOriginal()
                && (showParent || sourcePolicy.mode() == IntegrationMode.HIDE_ORIGINAL_ONLY)) {
            diagnostics.skip(source, skipReason);
        }
        String expected = rules != null && providerReady ? rules.expectedSourceLine() : null;
        String localizedDefault = null;
        if (expected != null) {
            String key = sourcePolicy.presentation() == SourcePresentation.JAWMS_ANCIENT_SAGE
                    ? "setworked.ebwizardry_sage.jawms_wand"
                    : "setworked.ebwizardry_sage.jawms";
            localizedDefault = I18n.format(key, rules.displayPoints());
        } else if (sourcePolicy != null && sourcePolicy.presentation() == SourcePresentation.ANCIENT_WARLOCK) {
            localizedDefault = WarlockDescription.format(source, sourcePolicy.warlockPotency());
        }
        OwnedTooltipLines owned = SourceCapture.take(stack, lines, expected);
        if (source == JewelsSource.SET && sourcePolicy != null && sourcePolicy.canRemoveOriginal()) {
            int matched = ClientHooks.currentJewelsCount();
            providerReady = matched >= 0 && owned != null && owned.activeJewels() == matched;
            if (providerReady && matched >= source.activationThreshold()) {
                localizedDefault = I18n.format("setworked.ancientspellcraft_jewels_of_power.total", JewelsSource.potencyPoints(matched));
            } else if (matched >= 0 && !providerReady
                    && (showParent || sourcePolicy.mode() == IntegrationMode.HIDE_ORIGINAL_ONLY)) {
                diagnostics.skip(source, "the native Jewels count and current Setworks equipment could not be matched");
            }
        }
        if (showParent && request != null && request.event.get() == event) {
            for (IntegrationSet set : request.sets) {
                boolean sourceMatches = set == source;
                IntegrationPolicy policy = sourceMatches ? sourcePolicy : ClientHooks.policy(set);
                if (set.additiveHover()) {
                    boolean qualified = sourceMatches && ClientHooks.verifiedAbsent(set, event);
                    boolean currentEquipment = ClientHooks.currentEquipmentCount(set) >= 0;
                    if (qualified && currentEquipment && ItemHover.isChest(
                            Minecraft.getMinecraft().currentScreen)) {
                        if (ItemHover.defer(event, drawn ->
                                request.tooltip.appendChestAdditive(drawn, policy, set))) {
                            continue;
                        }
                        qualified = false;
                    }
                    request.tooltip.appendAdditive(lines, policy, qualified, currentEquipment, set);
                } else {
                    finish(request.tooltip, lines, sourceMatches ? owned : null, policy,
                            sourceMatches && providerReady, set, sourceMatches ? localizedDefault : null);
                }
            }
            if (request.sets.contains(source)) {
                return;
            }
        }
        if (source == null || source.additiveHover()) {
            return;
        }
        if (sourcePolicy != null && sourcePolicy.mode() == IntegrationMode.HIDE_ORIGINAL_ONLY) {
            finish(ManagedTooltip.NO_PARENT, lines, owned, sourcePolicy, providerReady, source, null);
        } else if (showParent && sourcePolicy != null && sourcePolicy.canRemoveOriginal() && providerReady
                && ClientStore.get().state().allSatisfiedPieces().containsKey(source.setId())) {
            unavailable(source);
        }
    }

    void finishCrystalite(ItemTooltipEvent event, OwnedTooltipLines original, boolean scoped) {
        if (scoped && ItemHover.isVanillaChestFormatter(event)) {
            List<String> uncolored = event.getToolTip();
            int index = original.uniqueIndex(uncolored);
            if (index <= 0) {
                return;
            }
            // GuiScreen returns this same list after prefixing its title with rarity and each other line with gray.
            TextFormatting rarity = event.getItemStack().getItem().getForgeRarity(event.getItemStack()).getColor();
            List<String> colored = new ArrayList<>(uncolored.size());
            for (int line = 0; line < uncolored.size(); line++) {
                colored.add((line == 0 ? rarity : TextFormatting.GRAY) + uncolored.get(line));
            }
            ItemHover.deferBeforeAdditions(event, drawn -> {
                if (canCorrectCrystalite(event) && colored.equals(drawn)) {
                    drawn.remove(index);
                }
            });
        } else if (scoped) {
            ItemHover.deferBeforeAdditions(event, drawn -> removeCrystaliteLine(event, original, drawn));
        } else {
            removeCrystaliteLine(event, original, event.getToolTip());
        }
    }

    private static boolean canCorrectCrystalite(ItemTooltipEvent event) {
        return ClientHooks.mayCorrectCrystalite(event) && CrystaliteTooltip.hasUntranslatedOriginal(event);
    }

    private static void removeCrystaliteLine(ItemTooltipEvent event, OwnedTooltipLines original, List<String> drawn) {
        if (canCorrectCrystalite(event)) {
            original.remove(drawn);
        }
    }

    void reset() {
        pending.remove();
        SourceCapture.clear();
        diagnostics.clear();
    }

    private static boolean manages(DisplaySnapshot snapshot, IntegrationSet set) {
        IntegrationPolicy policy = ClientHooks.policy(set);
        return set.additiveHover() || policy == null || policy.mode() != IntegrationMode.DISABLED
                || (!policy.authoredReplacement() && ManagedTooltip.hasMirror(snapshot, set));
    }

    private static DisplaySnapshot withoutUnmanagedMirrors(DisplaySnapshot snapshot, List<String> setIds) {
        List<DisplaySnapshot.BonusDisplay> filtered = null;
        for (DisplaySnapshot.BonusDisplay bonus : snapshot.bonuses()) {
            IntegrationSet set = IntegrationCatalog.forBonus(bonus.id());
            if (set == null) {
                continue;
            }
            IntegrationPolicy policy = ClientHooks.policy(set);
            if (policy != null && policy.authoredMirror(set, bonus.id())) {
                continue;
            }
            for (String id : setIds) {
                if (bonus.displayedUnder(id)) {
                    if (filtered == null) {
                        filtered = new ArrayList<>(snapshot.bonuses());
                    }
                    filtered.remove(bonus);
                    break;
                }
            }
        }
        return filtered == null ? snapshot : new DisplaySnapshot(snapshot.sets(), filtered);
    }

    private void finish(ManagedTooltip tooltip, List<String> lines, OwnedTooltipLines owned, IntegrationPolicy policy,
                        boolean sourceMatches, IntegrationSet set, String localizedDefault) {
        switch (tooltip.finish(lines, owned, policy, sourceMatches, set, localizedDefault)) {
            case REPLACEMENT_UNAVAILABLE:
                unavailable(set);
                break;
            case SOURCE_UNPROVEN:
                diagnostics.skip(set, "the original tooltip lines could not be uniquely identified");
                break;
            default:
                break;
        }
    }

    private void unavailable(IntegrationSet set) {
        diagnostics.skip(set, "the managed Setworks presentation is unavailable");
    }

    private static final class RenderRequest {
        private final WeakReference<ItemTooltipEvent> event;
        private final ManagedTooltip tooltip;
        private final List<IntegrationSet> sets;

        private RenderRequest(ItemTooltipEvent event, ManagedTooltip tooltip, List<IntegrationSet> sets) {
            this.event = new WeakReference<>(event);
            this.tooltip = tooltip;
            this.sets = sets;
        }
    }
}
