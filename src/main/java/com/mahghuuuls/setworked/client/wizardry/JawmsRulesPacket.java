package com.mahghuuuls.setworked.client.wizardry;

import com.mahghuuuls.setworked.integration.IntegrationCatalog;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.SourcePresentation;
import com.mahghuuuls.setworked.integration.wizardry.JawmsSource;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Reads the Sage fields from the optional provider's own checked clientbound packet. */
public final class JawmsRulesPacket {
    private JawmsRulesPacket() {
    }

    public static JawmsDisplayRules read(IMessage message) {
        Decoder decoder = VerifiedDecoder.DECODER;
        if (decoder == null || !decoder.packet.isInstance(message)) {
            return null;
        }
        try {
            return decoder.decode(message);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            return null;
        }
    }

    public static boolean matchesEffectiveRevision(long revision) {
        Decoder decoder = VerifiedDecoder.DECODER;
        if (decoder == null) {
            return false;
        }
        try {
            return (long) decoder.effectiveRevision.invoke(null) == revision;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            return false;
        }
    }

    private static final class VerifiedDecoder {
        private static final Decoder DECODER = resolve();

        private static Decoder resolve() {
            if (!JawmsSource.isQualified()) {
                return null;
            }
            try {
                return new Decoder();
            } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
                return null;
            }
        }
    }

    private static final class Decoder {
        private final Class<?> packet;
        private final Method valid;
        private final Method revision;
        private final Method generated;
        private final Method configured;
        private final Method efficiency;
        private final Method efficiencyEnabled;
        private final Method sagePoints;
        private final Method ruleItem;
        private final Method ruleMetadata;
        private final Method effectiveRevision;

        private Decoder() throws ReflectiveOperationException {
            packet = Class.forName(JawmsSource.RULES_MESSAGE, false, JawmsRulesPacket.class.getClassLoader());
            valid = packet.getMethod("isValid");
            revision = packet.getMethod("getRevision");
            generated = packet.getMethod("getGeneratedWizardryArmorIds");
            configured = packet.getMethod("getItemRules");
            efficiency = packet.getMethod("getArmorEfficiencyProfile");
            efficiencyEnabled = efficiency.getReturnType().getMethod("isEnabled");
            sagePoints = efficiency.getReturnType().getMethod("getSageNonmatchingFullSet");
            Class<?> rule = Class.forName("com.mahghuuuls.jawms.internal.rules.ConfiguredItemRule",
                    false, JawmsRulesPacket.class.getClassLoader());
            ruleItem = rule.getMethod("getItemId");
            ruleMetadata = rule.getMethod("getMetadata");
            Class<?> clientRules = Class.forName("com.mahghuuuls.jawms.client.ClientGameplayRules",
                    false, JawmsRulesPacket.class.getClassLoader());
            effectiveRevision = clientRules.getMethod("getRevision");
        }

        private JawmsDisplayRules decode(Object message) throws ReflectiveOperationException {
            if (!(boolean) valid.invoke(message)) {
                return null;
            }
            long revisionValue = (long) revision.invoke(message);
            Object profile = efficiency.invoke(message);
            boolean enabled = (boolean) efficiencyEnabled.invoke(profile);
            double points = (double) sagePoints.invoke(profile);
            if (revisionValue < 0 || !Double.isFinite(points) || points < 0) {
                return null;
            }

            Set<ResourceLocation> generatedSage = new HashSet<>();
            for (Object entry : (List<?>) generated.invoke(message)) {
                ResourceLocation id = (ResourceLocation) entry;
                if (isSage(id)) {
                    generatedSage.add(id);
                }
            }
            Map<ResourceLocation, Set<Integer>> configuredSage = new HashMap<>();
            for (Object entry : (List<?>) configured.invoke(message)) {
                ResourceLocation id = (ResourceLocation) ruleItem.invoke(entry);
                if (isSage(id)) {
                    configuredSage.computeIfAbsent(id, ignored -> new HashSet<>()).add((int) ruleMetadata.invoke(entry));
                }
            }
            return new JawmsDisplayRules(revisionValue, enabled, points, generatedSage, configuredSage);
        }

        private static boolean isSage(ResourceLocation id) {
            IntegrationSet set = IntegrationCatalog.forItem(id);
            return set != null && SourcePresentation.JAWMS_SAGE.appliesTo(set);
        }
    }
}
