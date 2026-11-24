package com.mahghuuuls.setworked.integration;

import com.mahghuuuls.setworked.compat.setworks.SetworksBridge;
import com.mahghuuuls.setworked.integration.mocreatures.MoCreaturesSource;
import com.mahghuuuls.setworked.integration.mocreatures.ScorpionSet;
import com.mahghuuuls.setworked.network.ModeMessage;
import com.mahghuuuls.setworks.api.RegistrationResult;
import net.minecraftforge.common.config.Configuration;

import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class ServerIntegrations {
    private final SkipLog diagnostics = new SkipLog();
    private final Map<ScorpionSet, IntegrationMode> configured = new HashMap<>();
    private final Set<ScorpionSet> readySources = new HashSet<>();
    private final Set<ScorpionSet> registered = new HashSet<>();

    public ServerIntegrations(File file) {
        Configuration configuration = new Configuration(file);
        configuration.load();
        for (ScorpionSet set : ScorpionSet.ALL) {
            String key = set.setId();
            String value = configuration.get("integrations", key, IntegrationMode.INTEGRATED.label(),
                    "Integrated, Hide original only, or Disabled. Takes effect on game or dedicated server restart.")
                    .getString();
            configured.put(set, IntegrationMode.parse(value));
        }
        if (configuration.hasChanged()) {
            configuration.save();
        }
    }

    public void register(boolean bridgeReady) {
        MoCreaturesSource moCreatures = MoCreaturesSource.open();
        for (ScorpionSet set : ScorpionSet.ALL) {
            IntegrationMode mode = configured.get(set);
            MoCreaturesSource.Readiness source = moCreatures.readiness(set);
            if (source == MoCreaturesSource.Readiness.ABSENT || mode == IntegrationMode.DISABLED) {
                continue;
            }
            if (mode == null) {
                diagnostics.skip(set, "invalid mode in setworked.cfg; choose Integrated, Hide original only, or Disabled");
                continue;
            }
            if (!source.hasVerifiedEquipment()) {
                diagnostics.skip(set, sourceReason(source));
                continue;
            }
            if (!bridgeReady) {
                diagnostics.skip(set, "the Setworks tooltip bridge could not be verified");
                continue;
            }

            if (source == MoCreaturesSource.Readiness.READY) {
                readySources.add(set);
            } else {
                diagnostics.skip(set, sourceReason(source));
            }
            boolean mirror = mode == IntegrationMode.INTEGRATED && readySources.contains(set);
            RegistrationResult result = SetworksBridge.register(set, mirror);
            if (result.isOk()) {
                registered.add(set);
            } else {
                diagnostics.skip(set, "Setworks registration failed: " + result.message());
            }
        }
    }

    public ModeMessage freeze(boolean bridgeReady) {
        Map<String, IntegrationPolicy> policies = new HashMap<>();
        for (ScorpionSet set : ScorpionSet.ALL) {
            boolean verified = registered.contains(set) && SetworksBridge.eligible(set);
            if (registered.contains(set) && !verified) {
                diagnostics.skip(set, "the final Setworks definition changed the original equipment requirements");
            }
            IntegrationMode mode = registered.contains(set) ? configured.get(set) : IntegrationMode.DISABLED;
            boolean authored = bridgeReady && SetworksBridge.isAuthoredReplacement(set);
            policies.put(set.setId(), new IntegrationPolicy(mode, readySources.contains(set), verified, authored));
        }
        return new ModeMessage(policies);
    }

    private static String sourceReason(MoCreaturesSource.Readiness source) {
        switch (source) {
            case UNSUPPORTED:
                return "this Mo' Creatures version has no verified integration";
            case ITEMS_UNAVAILABLE:
                return "the expected armor items or slots could not be verified";
            case EFFECT_DISABLED:
                return "Mo' Creatures ArmorSetEffects is off";
            default:
                return "Mo' Creatures ArmorSetEffects could not be read";
        }
    }
}
