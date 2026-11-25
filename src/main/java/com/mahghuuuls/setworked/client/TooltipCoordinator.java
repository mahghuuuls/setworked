package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.integration.IntegrationMode;
import com.mahghuuuls.setworked.integration.IntegrationPolicy;
import com.mahghuuuls.setworked.integration.SkipLog;
import com.mahghuuuls.setworked.integration.IntegrationCatalog;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworks.client.ClientConfig;
import com.mahghuuuls.setworks.client.ClientStore;
import com.mahghuuuls.setworks.client.TooltipRenderer;
import com.mahghuuuls.setworks.network.DisplaySnapshot;
import com.mahghuuuls.setworks.network.DisplayState;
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
        OwnedTooltipLines owned = SourceCapture.take(event.getItemStack(), lines);
        IntegrationSet source = IntegrationCatalog.forItem(event.getItemStack().getItem().getRegistryName());
        boolean showParent = ClientConfig.showTooltips();
        if (showParent && request != null && request.event.get() == event) {
            for (IntegrationSet set : request.sets) {
                boolean sourceMatches = set == source;
                finish(request.tooltip, lines, sourceMatches ? owned : null, ClientHooks.policy(set), sourceMatches, set);
            }
            if (request.sets.contains(source)) {
                return;
            }
        }
        if (source == null) {
            return;
        }
        IntegrationPolicy policy = ClientHooks.policy(source);
        if (policy != null && policy.mode() == IntegrationMode.HIDE_ORIGINAL_ONLY) {
            finish(ManagedTooltip.NO_PARENT, lines, owned, policy, true, source);
        } else if (showParent && policy != null && policy.canRemoveOriginal()
                && ClientStore.get().state().allSatisfiedPieces().containsKey(source.setId())) {
            unavailable(source);
        }
    }

    void reset() {
        pending.remove();
        SourceCapture.clear();
        diagnostics.clear();
    }

    private static boolean manages(DisplaySnapshot snapshot, IntegrationSet set) {
        IntegrationPolicy policy = ClientHooks.policy(set);
        return policy == null || policy.mode() != IntegrationMode.DISABLED
                || (!policy.authoredReplacement()
                && ManagedTooltip.hasMirror(snapshot, set, Collections.singletonList(set.setId())));
    }

    private static DisplaySnapshot withoutUnmanagedMirrors(DisplaySnapshot snapshot, List<String> setIds) {
        List<DisplaySnapshot.BonusDisplay> filtered = null;
        for (DisplaySnapshot.BonusDisplay bonus : snapshot.bonuses()) {
            IntegrationSet set = IntegrationCatalog.forBonus(bonus.id());
            if (set == null) {
                continue;
            }
            IntegrationPolicy policy = ClientHooks.policy(set);
            if (policy != null && policy.authoredReplacement()) {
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
                        boolean sourceMatches, IntegrationSet set) {
        switch (tooltip.finish(lines, owned, policy, sourceMatches, set)) {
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
