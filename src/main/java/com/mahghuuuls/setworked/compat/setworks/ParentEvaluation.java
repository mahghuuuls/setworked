package com.mahghuuuls.setworked.compat.setworks;

import com.mahghuuuls.setworked.integration.IntegrationCatalog;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.SkipLog;
import com.mahghuuuls.setworked.integration.aether.AetherSource;
import com.mahghuuuls.setworked.integration.wizardry.JewelsSource;
import com.mahghuuuls.setworks.core.eval.EvaluationInput;
import com.mahghuuuls.setworks.core.eval.PlayerSetState;
import com.mahghuuuls.setworks.core.location.LocationView;
import com.mahghuuuls.setworks.core.match.CompiledDefinitions;
import com.mahghuuuls.setworks.core.match.CompiledSet;
import com.mahghuuuls.setworks.core.match.PieceAssignment;
import com.mahghuuuls.setworks.core.match.SlotCandidate;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/** Shares one bounded source observation with the pinned parent's scan and evaluation. */
public final class ParentEvaluation {
    public interface ScanHookInstalled {}
    public interface EvaluationHookInstalled {}
    public interface AetherCandidateHookInstalled {}

    static final String HOOK_BELT = "setworked:jewels_hook_belt";
    static final String STORED_ARTEFACT = "setworked:jewels_stored_artefact";
    static final String AETHER_ELIGIBILITY = "setworked:aether_glove_eligibility";
    private static final ThreadLocal<Scan> CURRENT = new ThreadLocal<>();
    private static final SkipLog DIAGNOSTICS = new SkipLog();
    private static volatile JewelsSource source;
    private static volatile AetherBinding aether;

    private ParentEvaluation() {}

    static boolean hooksInstalled(Class<?> tracker, Class<?> evaluator) {
        return ScanHookInstalled.class.isAssignableFrom(tracker)
                && EvaluationHookInstalled.class.isAssignableFrom(evaluator);
    }

    static void bind(JewelsSource verifiedSource) {
        source = verifiedSource;
    }

    static void bindAether(AetherSource source, Collection<IntegrationSet> sets) {
        aether = sets.isEmpty() ? null : new AetherBinding(source, sets);
    }

    public static void refreshAetherSettings() {
        AetherBinding binding = aether;
        if (binding != null) {
            binding.source.refreshSettings();
        }
    }

    static ItemStack nativeGlove(AetherSource source, EntityPlayer player) {
        Scan scan = CURRENT.get();
        return scan != null && scan.player.equals(player.getUniqueID()) && scan.glove != null
                ? scan.glove.stack : source.readGlove(player).stack;
    }

    public static void refreshJewelsSettings() {
        JewelsSource current = source;
        if (current != null) {
            current.refreshSettings();
        }
    }

    public static boolean integratedJewelsSettingsAvailable() {
        JewelsSource current = source;
        return current != null && current.settingsAvailable();
    }

    public static Set<String> scan(LocationView view, EntityPlayer player, PlayerSetState previous) {
        CURRENT.remove();
        JewelsSource current = source;
        AetherBinding binding = aether;
        if (current == null && binding == null) {
            return view.scan(player);
        }
        JewelsSource.Accessories accessories = current == null ? null : current.readAccessories(player);
        AetherSource.Glove glove = binding == null ? null : binding.source.readGlove(player);
        Scan scan = new Scan(player.getUniqueID(), accessories, glove);
        CURRENT.set(scan);
        Set<String> changed;
        try {
            changed = view.scan(player);
        } catch (RuntimeException | Error failure) {
            CURRENT.remove();
            throw failure;
        }
        Set<String> scheduled = changed;
        if (accessories != null) {
            if (!scan.jewelsEligible()) {
                DIAGNOSTICS.skip(JewelsSource.SET, accessories.failure);
            }
            scheduled = withEligibilityChange(changed, previous, scan.jewelsEligible());
            scan.eligibilityOnlyHookChange = scheduled != changed;
        }
        if (binding != null) {
            if (glove.failure != null) {
                for (String id : binding.gloves.keySet()) {
                    DIAGNOSTICS.skip(IntegrationCatalog.forSet(id), glove.failure);
                }
            }
            if (!changed.contains(binding.source.location())
                    && aetherChanged(binding.gloves, previous, glove, binding.source.bridged())) {
                // This is a dispatch key, not a registered physical location.
                scheduled = new LinkedHashSet<>(scheduled);
                scheduled.add(AETHER_ELIGIBILITY);
            }
        }
        return scheduled;
    }

    static Set<String> withEligibilityChange(Set<String> changed, PlayerSetState previous, boolean eligible) {
        boolean evaluated = previous != null && previous.sets().containsKey(JewelsSource.SET.setId());
        if (evaluated == eligible || changed.contains(HOOK_BELT)) {
            return changed;
        }
        // Use the existing location to wake the tracker. The evaluator narrows this signal to Jewels.
        Set<String> affected = new LinkedHashSet<>(changed);
        affected.add(HOOK_BELT);
        return affected;
    }

    static boolean aetherChanged(Map<String, ResourceLocation> gloves, PlayerSetState previous,
                                AetherSource.Glove glove, boolean bridged) {
        ResourceLocation selectedItem = glove.stack.isEmpty() ? null : glove.stack.getItem().getRegistryName();
        for (Map.Entry<String, ResourceLocation> entry : gloves.entrySet()) {
            PlayerSetState.SetState old = previous == null ? null : previous.sets().get(entry.getKey());
            if ((old != null) != (glove.failure == null)) {
                return true;
            }
            if (old != null && bridged) {
                SlotCandidate oldGlove = old.satisfiedPieces().get(AetherSource.GLOVE_PIECE);
                String nextKey = entry.getValue().equals(selectedItem) ? glove.ringKey : null;
                if (!Objects.equals(oldGlove == null ? null : oldGlove.slotKey(), nextKey)) {
                    return true;
                }
            }
        }
        return false;
    }

    static JewelsSource.Accessories locations(JewelsSource current, EntityPlayer player) {
        Scan scan = CURRENT.get();
        return scan != null && scan.accessories != null && scan.player.equals(player.getUniqueID())
                ? scan.accessories : current.readAccessories(player);
    }

    public static Collection<CompiledSet> setsFor(CompiledDefinitions definitions, EvaluationInput input) {
        Scan scan = scanFor(input);
        Collection<CompiledSet> sets = availableSets(definitions, source == null || scan != null && scan.jewelsEligible());
        AetherBinding binding = aether;
        if (binding == null || scan != null && scan.glove != null && scan.glove.failure == null) {
            return sets;
        }
        List<CompiledSet> available = new ArrayList<>(sets);
        available.removeIf(set -> binding.gloves.containsKey(set.id()));
        return available;
    }

    public static List<String> changedSets(CompiledDefinitions definitions, String location, EvaluationInput input) {
        Scan scan = scanFor(input);
        AetherBinding binding = aether;
        if (binding != null && AETHER_ELIGIBILITY.equals(location)) {
            return binding.ids;
        }
        return setsReferencing(definitions, location, scan != null && scan.eligibilityOnlyHookChange);
    }

    public static Map<String, SlotCandidate> assign(CompiledSet set, List<SlotCandidate> candidates,
                                                     EvaluationInput input) {
        AetherBinding binding = aether;
        if (binding == null || !binding.source.bridged() || !binding.gloves.containsKey(set.id())) {
            return PieceAssignment.assign(set, candidates);
        }
        Scan scan = scanFor(input);
        String key = scan == null || scan.glove == null ? null : scan.glove.ringKey;
        return assignSelectedRing(set, candidates, key);
    }

    static Map<String, SlotCandidate> assignSelectedRing(CompiledSet set, List<SlotCandidate> candidates,
                                                         String key) {
        List<SlotCandidate> scoped = new ArrayList<>(candidates);
        scoped.removeIf(slot -> AetherSource.RING_LOCATION.equals(slot.locationId()) && !slot.slotKey().equals(key));
        return PieceAssignment.assign(set, scoped);
    }

    static List<String> setsReferencing(CompiledDefinitions definitions, String location, boolean eligibilityOnly) {
        return eligibilityOnly && HOOK_BELT.equals(location)
                ? Collections.singletonList(JewelsSource.SET.setId()) : definitions.setsReferencing(location);
    }

    private static Scan scanFor(EvaluationInput input) {
        Scan scan = CURRENT.get();
        return scan != null && input.player() instanceof EntityPlayer
                && scan.player.equals(((EntityPlayer) input.player()).getUniqueID()) ? scan : null;
    }

    static Collection<CompiledSet> availableSets(CompiledDefinitions definitions, boolean eligible) {
        CompiledSet jewels = definitions.set(JewelsSource.SET.setId());
        if (eligible || jewels == null) {
            return definitions.sets();
        }
        List<CompiledSet> available = new ArrayList<>(definitions.sets());
        available.remove(jewels);
        return available;
    }

    public static void clearScan() {
        CURRENT.remove();
    }

    private static final class Scan {
        private final UUID player;
        private final JewelsSource.Accessories accessories;
        private final AetherSource.Glove glove;
        private boolean eligibilityOnlyHookChange;

        private Scan(UUID player, JewelsSource.Accessories accessories, AetherSource.Glove glove) {
            this.player = player;
            this.accessories = accessories;
            this.glove = glove;
        }

        private boolean jewelsEligible() {
            return accessories != null && accessories.failure == null;
        }
    }

    private static final class AetherBinding {
        private final AetherSource source;
        private final Map<String, ResourceLocation> gloves;
        private final List<String> ids;

        private AetherBinding(AetherSource source, Collection<IntegrationSet> sets) {
            this.source = source;
            Map<String, ResourceLocation> bound = new LinkedHashMap<>();
            for (IntegrationSet set : sets) {
                bound.put(set.setId(), set.accessory());
            }
            this.gloves = Collections.unmodifiableMap(bound);
            this.ids = Collections.unmodifiableList(new ArrayList<>(bound.keySet()));
        }
    }
}
