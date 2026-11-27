package com.mahghuuuls.setworked.integration;

import com.mahghuuuls.setworked.SetworkedMod;
import com.mahghuuuls.setworked.compat.setworks.SetworksBridge;
import com.mahghuuuls.setworked.integration.aether.AetherSource;
import com.mahghuuuls.setworked.integration.ancientbeasts.AncientBeastsSource;
import com.mahghuuuls.setworked.integration.betterend.BetterEndSource;
import com.mahghuuuls.setworked.integration.cqr.CqrSource;
import com.mahghuuuls.setworked.integration.dungeonadditions.DungeonAdditionsSource;
import com.mahghuuuls.setworked.integration.endexpansion.EndExpansionSource;
import com.mahghuuuls.setworked.integration.mocreatures.MoCreaturesSource;
import com.mahghuuuls.setworked.integration.mocreatures.ScorpionSet;
import com.mahghuuuls.setworked.integration.shipwrecks.ShipwrecksSource;
import com.mahghuuuls.setworked.integration.stygian.StygianSource;
import com.mahghuuuls.setworked.integration.wizardry.JewelsSource;
import com.mahghuuuls.setworked.integration.wizardry.WizardrySource;
import com.mahghuuuls.setworked.network.ModeMessage;
import com.mahghuuuls.setworks.api.RegistrationResult;
import net.minecraftforge.common.config.Configuration;

import java.io.File;
import java.util.Collections;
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
    private JewelsSource liveJewels;
    private AetherSource aether;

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
        WizardrySource wizardry = WizardrySource.open();
        SetworkedMod.side.setSageTooltipSource(wizardry.sagePresentation());
        sources.put(WizardrySource.SOURCE, wizardry::readiness);
        JewelsSource jewels = JewelsSource.open();
        sources.put(JewelsSource.MOD_ID, set -> jewels.readiness());
        aether = AetherSource.open();
        SetworkedMod.side.setAetherTooltipSource(aether.hasVerifiedTooltipSource());
        sources.put(AetherSource.MOD_ID, set -> aether.readiness());
        CqrSource cqr = CqrSource.open();
        SetworkedMod.side.setCqrTooltipSource(cqr.verifiedArtifact());
        sources.put(CqrSource.MOD_ID, cqr::readiness);
        EndExpansionSource endExpansion = EndExpansionSource.open();
        SetworkedMod.side.setEndExpansionTooltipSource(endExpansion.verifiedArtifact());
        sources.put(EndExpansionSource.MOD_ID, endExpansion::readiness);
        SourceReadiness betterEnd = BetterEndSource.readiness();
        SetworkedMod.side.setBetterEndTooltipSource(betterEnd.hasVerifiedEquipment());
        sources.put(BetterEndSource.MOD_ID, set -> betterEnd);
        SourceReadiness ancientBeasts = AncientBeastsSource.readiness();
        SetworkedMod.side.setAncientBeastsTooltipSource(ancientBeasts.hasVerifiedEquipment());
        sources.put(AncientBeastsSource.MOD_ID, set -> ancientBeasts);
        DungeonAdditionsSource dungeonAdditions = DungeonAdditionsSource.open();
        SetworkedMod.side.setDungeonAdditionsTooltipSource(dungeonAdditions.verifiedArtifact());
        sources.put(DungeonAdditionsSource.MOD_ID, dungeonAdditions::readiness);
        SourceReadiness shipwrecks = ShipwrecksSource.readiness();
        SetworkedMod.side.setShipwrecksTooltipSource(shipwrecks.hasVerifiedEquipment());
        sources.put(ShipwrecksSource.MOD_ID, set -> shipwrecks);
        SourceReadiness stygian = StygianSource.readiness();
        SetworkedMod.side.setStygianTooltipSource(stygian.hasVerifiedEquipment());
        sources.put(StygianSource.MOD_ID, set -> stygian);
        RegistrationResult nativeAetherLocation = null;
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

            if (set == JewelsSource.SET) {
                if (!SetworksBridge.supportsJewelsEvaluation()) {
                    diagnostics.skip(set, "the Setworks Jewels evaluation hooks could not be verified");
                    continue;
                }
                RegistrationResult locations = SetworksBridge.registerJewelsLocations(jewels);
                if (!locations.isOk()) {
                    diagnostics.skip(set, "Setworks could not register Jewels accessory locations: " + locations.message());
                    continue;
                }
                liveJewels = jewels;
            }

            boolean aetherSet = AetherSource.MOD_ID.equals(set.source());
            if (aetherSet) {
                if (!SetworksBridge.supportsAetherEvaluation(aether.bridged())) {
                    diagnostics.skip(set, "the required Setworks Aether evaluation or ring assignment hooks could not be verified");
                    continue;
                }
                if (!aether.bridged()) {
                    if (nativeAetherLocation == null) {
                        nativeAetherLocation = SetworksBridge.registerNativeAetherLocation(aether);
                    }
                    if (!nativeAetherLocation.isOk()) {
                        diagnostics.skip(set, "Setworks could not register the native Aether glove location: "
                                + nativeAetherLocation.message());
                        continue;
                    }
                }
            }

            if (source.presentation() != SourcePresentation.UNAVAILABLE) {
                readySources.put(set, source);
            } else {
                diagnostics.skip(set, source.reason());
            }
            Set<String> mirrors = mode == IntegrationMode.INTEGRATED
                    ? source.presentation().applicableMirrors(set) : Collections.emptySet();
            RegistrationResult result = SetworksBridge.register(set, mirrors, aetherSet ? aether.location() : null);
            if (result.isOk()) {
                registered.add(set);
            } else {
                diagnostics.skip(set, "Setworks registration failed: " + result.message());
            }
        }
    }

    public ModeMessage freeze(boolean bridgeReady) {
        SetworksBridge.bindFinalJewels(liveJewels);
        Map<String, IntegrationPolicy> policies = new HashMap<>();
        Set<IntegrationSet> boundAether = new HashSet<>();
        for (IntegrationSet set : IntegrationCatalog.ALL) {
            boolean aetherSet = AetherSource.MOD_ID.equals(set.source());
            boolean verified = registered.contains(set)
                    && SetworksBridge.eligible(set, aetherSet ? aether.location() : null);
            if (aetherSet && verified) {
                boundAether.add(set);
            }
            if (registered.contains(set) && !verified) {
                diagnostics.skip(set, "the final Setworks definition changed the original equipment requirements");
            }
            IntegrationMode mode = registered.contains(set) ? configured.get(set) : IntegrationMode.DISABLED;
            int authored = bridgeReady ? SetworksBridge.authoredMirrorMask(set) : 0;
            SourceReadiness source = readySources.getOrDefault(set, SourceReadiness.ABSENT);
            policies.put(set.setId(), new IntegrationPolicy(mode, source.presentation(), verified, authored,
                    source.warlockPotency()));
        }
        SetworksBridge.bindFinalAether(aether, boundAether);
        return new ModeMessage(policies);
    }

}
