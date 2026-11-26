package com.mahghuuuls.setworked.compat.setworks;

import com.mahghuuuls.setworked.integration.SkipLog;
import com.mahghuuuls.setworked.integration.wizardry.JewelsSource;
import com.mahghuuuls.setworks.core.eval.EvaluationInput;
import com.mahghuuuls.setworks.core.eval.PlayerSetState;
import com.mahghuuuls.setworks.core.location.LocationView;
import com.mahghuuuls.setworks.core.match.CompiledDefinitions;
import com.mahghuuuls.setworks.core.match.CompiledSet;
import net.minecraft.entity.player.EntityPlayer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Presents one consistent source observation to the parent scan and set evaluation. */
public final class JewelsEvaluation {
    public interface ScanHookInstalled {}
    public interface EvaluationHookInstalled {}

    static final String HOOK_BELT = "setworked:jewels_hook_belt";
    static final String STORED_ARTEFACT = "setworked:jewels_stored_artefact";
    private static final ThreadLocal<Scan> CURRENT = new ThreadLocal<>();
    private static final SkipLog DIAGNOSTICS = new SkipLog();
    private static volatile JewelsSource source;

    private JewelsEvaluation() {}

    static boolean hooksInstalled(Class<?> tracker, Class<?> evaluator) {
        return ScanHookInstalled.class.isAssignableFrom(tracker)
                && EvaluationHookInstalled.class.isAssignableFrom(evaluator);
    }

    static void bind(JewelsSource verifiedSource) {
        source = verifiedSource;
    }

    public static void refreshSourceSettings() {
        JewelsSource current = source;
        if (current != null) {
            current.refreshSettings();
        }
    }

    public static boolean integratedSettingsAvailable() {
        JewelsSource current = source;
        return current != null && current.settingsAvailable();
    }

    public static Set<String> scan(LocationView view, EntityPlayer player, PlayerSetState previous) {
        CURRENT.remove();
        JewelsSource current = source;
        if (current == null) {
            return view.scan(player);
        }
        JewelsSource.Accessories accessories = current.readAccessories(player);
        Scan scan = new Scan(player.getUniqueID(), accessories);
        CURRENT.set(scan);
        Set<String> changed;
        try {
            changed = view.scan(player);
        } catch (RuntimeException | Error failure) {
            CURRENT.remove();
            throw failure;
        }
        if (accessories.failure != null) {
            DIAGNOSTICS.skip(JewelsSource.SET, accessories.failure);
        }
        Set<String> scheduled = withEligibilityChange(changed, previous, scan.eligible);
        scan.eligibilityOnlyHookChange = scheduled != changed;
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

    static JewelsSource.Accessories locations(JewelsSource current, EntityPlayer player) {
        Scan scan = CURRENT.get();
        return scan != null && scan.player.equals(player.getUniqueID()) ? scan.accessories : current.readAccessories(player);
    }

    public static Collection<CompiledSet> setsFor(CompiledDefinitions definitions, EvaluationInput input) {
        if (source == null) {
            return definitions.sets();
        }
        Scan scan = scanFor(input);
        return availableSets(definitions, scan != null && scan.eligible);
    }

    public static List<String> changedSets(CompiledDefinitions definitions, String location, EvaluationInput input) {
        Scan scan = scanFor(input);
        return setsReferencing(definitions, location, scan != null && scan.eligibilityOnlyHookChange);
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
        private final boolean eligible;
        private boolean eligibilityOnlyHookChange;

        private Scan(UUID player, JewelsSource.Accessories accessories) {
            this.player = player;
            this.accessories = accessories;
            this.eligible = accessories.failure == null;
        }
    }
}
