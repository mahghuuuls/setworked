package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.integration.IntegrationMode;
import com.mahghuuuls.setworked.integration.IntegrationPolicy;
import com.mahghuuuls.setworked.integration.SkipLog;
import com.mahghuuuls.setworked.integration.mocreatures.ScorpionSet;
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
        ScorpionSet set = ScorpionSet.EARTH;
        IntegrationPolicy policy = ClientHooks.policy(set);
        boolean stockMirror = policy == null || !policy.authoredReplacement();
        boolean staleMirror = stockMirror && ManagedTooltip.hasMirror(snapshot, set,
                Collections.singletonList(set.setId()));
        if (setIds.contains(set.setId()) && (policy == null || policy.mode() != IntegrationMode.DISABLED || staleMirror)) {
            pending.set(new RenderRequest(event, new ManagedTooltip(snapshot, state, shift, translator)));
            setIds = new ArrayList<>(setIds);
            setIds.remove(set.setId());
        }
        if (setIds.isEmpty()) {
            return Collections.emptyList();
        }

        DisplaySnapshot unmanaged = stockMirror && ManagedTooltip.hasMirror(snapshot, set, setIds)
                ? ManagedTooltip.withoutMirror(snapshot, set) : snapshot;
        return TooltipRenderer.render(unmanaged, state, setIds, shift, translator);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void finishTooltip(ItemTooltipEvent event) {
        RenderRequest request = pending.get();
        pending.remove();
        List<String> lines = event.getToolTip();
        OwnedTooltipLines owned = SourceCapture.take(event.getItemStack(), lines);
        ScorpionSet set = ScorpionSet.EARTH;
        IntegrationPolicy policy = ClientHooks.policy(set);
        boolean sourceMatches = ScorpionSet.forItem(event.getItemStack().getItem().getRegistryName()) == set;
        boolean hideOnly = policy != null && policy.mode() == IntegrationMode.HIDE_ORIGINAL_ONLY;
        boolean showParent = ClientConfig.showTooltips();
        if (!showParent && !hideOnly) {
            return;
        }

        ManagedTooltip tooltip;
        if (showParent && request != null && request.event.get() == event) {
            tooltip = request.tooltip;
        } else if (hideOnly) {
            tooltip = ManagedTooltip.NO_PARENT;
        } else {
            if (sourceMatches && policy != null && policy.canRemoveOriginal()
                    && ClientStore.get().state().allSatisfiedPieces().containsKey(set.setId())) {
                unavailable(set);
            }
            return;
        }

        switch (tooltip.finish(lines, owned, policy, sourceMatches, set)) {
            case REPLACED:
                diagnostics.recovered(set);
                break;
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

    void reset() {
        pending.remove();
        SourceCapture.clear();
        diagnostics.clear();
    }

    private void unavailable(ScorpionSet set) {
        diagnostics.skip(set, "the managed Setworks presentation is unavailable");
    }

    private static final class RenderRequest {
        private final WeakReference<ItemTooltipEvent> event;
        private final ManagedTooltip tooltip;

        private RenderRequest(ItemTooltipEvent event, ManagedTooltip tooltip) {
            this.event = new WeakReference<>(event);
            this.tooltip = tooltip;
        }
    }
}
