package com.mahghuuuls.setworked.integration;

import com.mahghuuuls.setworked.compat.setworks.SetworksBridge;
import com.mahghuuuls.setworked.integration.mocreatures.MoCreaturesSource;
import com.mahghuuuls.setworked.integration.mocreatures.ScorpionSet;
import com.mahghuuuls.setworked.integration.wizardry.WizardrySource;
import com.mahghuuuls.setworked.network.ModeMessage;
import com.mahghuuuls.setworks.api.RegistrationResult;
import net.minecraftforge.common.config.Configuration;

import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public final class ServerIntegrations {
    private final SkipLog diagnostics = new SkipLog();
    private final Map<IntegrationSet, IntegrationMode> configured = new HashMap<>();
    private final Map<IntegrationSet, SourceReadiness> readySources = new HashMap<>();
    private final Set<IntegrationSet> registered = new HashSet<>();

    public ServerIntegrations(File file) {
        Configuration configuration = new Configuration(file);
        configuration.load();
        for (IntegrationSet set : IntegrationCatalog.ALL) {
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
        Map<String, Function<IntegrationSet, SourceReadiness>> sources = new HashMap<>();
        sources.put(ScorpionSet.SOURCE, MoCreaturesSource.open()::readiness);
        sources.put(WizardrySource.SOURCE, WizardrySource.open()::readiness);
        for (IntegrationSet set : IntegrationCatalog.ALL) {
            IntegrationMode mode = configured.get(set);
            SourceReadiness source = sources.get(set.source()).apply(set);
            if (source == SourceReadiness.ABSENT || mode == IntegrationMode.DISABLED) {
                continue;
            }
            if (mode == null) {
                diagnostics.skip(set, "invalid mode in setworked.cfg; choose Integrated, Hide original only, or Disabled");
                continue;
            }
            if (!source.hasVerifiedEquipment()) {
                diagnostics.skip(set, source.reason());
                continue;
            }
            if (!bridgeReady) {
                diagnostics.skip(set, "the Setworks tooltip bridge could not be verified");
                continue;
            }

            if (source.presentation() != SourcePresentation.UNAVAILABLE) {
                readySources.put(set, source);
            } else {
                diagnostics.skip(set, source.reason());
            }
            boolean mirror = mode == IntegrationMode.INTEGRATED && readySources.containsKey(set);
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
        for (IntegrationSet set : IntegrationCatalog.ALL) {
            boolean verified = registered.contains(set) && SetworksBridge.eligible(set);
            if (registered.contains(set) && !verified) {
                diagnostics.skip(set, "the final Setworks definition changed the original equipment requirements");
            }
            IntegrationMode mode = registered.contains(set) ? configured.get(set) : IntegrationMode.DISABLED;
            boolean authored = bridgeReady && SetworksBridge.isAuthoredReplacement(set);
            SourceReadiness source = readySources.getOrDefault(set, SourceReadiness.ABSENT);
            policies.put(set.setId(), new IntegrationPolicy(mode, source.presentation(), verified, authored,
                    source.warlockPotency()));
        }
        return new ModeMessage(policies);
    }

}
