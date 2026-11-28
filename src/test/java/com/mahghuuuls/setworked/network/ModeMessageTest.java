package com.mahghuuuls.setworked.network;

import com.mahghuuuls.setworked.integration.IntegrationMode;
import com.mahghuuuls.setworked.integration.IntegrationPolicy;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.SourcePresentation;
import com.mahghuuuls.setworked.integration.aether.AetherSource;
import com.mahghuuuls.setworked.integration.ancientbeasts.AncientBeastsSource;
import com.mahghuuuls.setworked.integration.ancientbeasts.ScaleCooldowns;
import com.mahghuuuls.setworked.integration.dungeonadditions.DungeonAdditionsSource;
import com.mahghuuuls.setworked.integration.mocreatures.ScorpionSet;
import com.mahghuuuls.setworked.integration.wizardry.WizardrySource;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModeMessageTest {
    @Test
    void preservesTheModeAndAuthoritativeFlagsForTheStableSet() {
        for (IntegrationMode mode : IntegrationMode.values()) {
            boolean verified = mode != IntegrationMode.DISABLED;
            ByteBuf buffer = Unpooled.buffer();
            try {
                message(new IntegrationPolicy(mode, SourcePresentation.STOCK, verified, true)).toBytes(buffer);
                ModeMessage received = new ModeMessage();
                received.fromBytes(buffer);
                IntegrationPolicy earth = received.policyFor(ScorpionSet.EARTH);
                assertEquals(mode, earth.mode());
                assertEquals(SourcePresentation.STOCK, earth.presentation());
                assertEquals(verified, earth.equipmentVerified());
                assertTrue(earth.authoredReplacement());
                assertEquals(verified, earth.canRemoveOriginal());
                assertEquals(0, buffer.readableBytes());
            } finally {
                buffer.release();
            }
        }
    }

    @Test
    void keepsSageAndScorpionPoliciesSeparate() {
        Map<String, IntegrationPolicy> policies = new LinkedHashMap<>();
        policies.put(ScorpionSet.EARTH.setId(), new IntegrationPolicy(IntegrationMode.INTEGRATED, SourcePresentation.STOCK, true, false));
        policies.put(WizardrySource.SAGE_NEUTRAL.setId(),
                new IntegrationPolicy(IntegrationMode.HIDE_ORIGINAL_ONLY, SourcePresentation.JAWMS_SAGE, true, true));
        ByteBuf buffer = Unpooled.buffer();
        try {
            new ModeMessage(policies).toBytes(buffer);
            ModeMessage decoded = new ModeMessage();
            decoded.fromBytes(buffer);
            assertEquals(IntegrationMode.INTEGRATED, decoded.policyFor(ScorpionSet.EARTH).mode());
            IntegrationPolicy sage = decoded.policyFor(WizardrySource.SAGE_NEUTRAL);
            assertEquals(IntegrationMode.HIDE_ORIGINAL_ONLY, sage.mode());
            assertEquals(SourcePresentation.JAWMS_SAGE, sage.presentation());
            assertTrue(sage.canRemoveOriginal());
            assertTrue(sage.authoredReplacement());
        } finally {
            buffer.release();
        }
    }

    @Test
    void preservesDistinctSageProfilesAndRejectsMixedProfileOutsideSage() {
        Map<String, IntegrationPolicy> policies = new LinkedHashMap<>();
        IntegrationSet fire = WizardrySource.SAGE_SETS.get(1);
        policies.put(WizardrySource.SAGE_NEUTRAL.setId(), new IntegrationPolicy(IntegrationMode.INTEGRATED,
                SourcePresentation.JAWMS_SAGE, true, false));
        policies.put(fire.setId(), new IntegrationPolicy(IntegrationMode.INTEGRATED,
                SourcePresentation.JAWMS_ANCIENT_SAGE, true, false));
        ByteBuf buffer = Unpooled.buffer();
        try {
            new ModeMessage(policies).toBytes(buffer);
            ModeMessage decoded = new ModeMessage();
            decoded.fromBytes(buffer);
            assertEquals(SourcePresentation.JAWMS_SAGE, decoded.policyFor(WizardrySource.SAGE_NEUTRAL).presentation());
            assertEquals(SourcePresentation.JAWMS_ANCIENT_SAGE, decoded.policyFor(fire).presentation());
            assertTrue(decoded.policyFor(fire).canRemoveOriginal());
        } finally {
            buffer.release();
        }
        reject(packet(ScorpionSet.EARTH.setId(), 0, 66));
        reject(packet(WizardrySource.SAGE_NEUTRAL.setId(), 0, 74));
        reject(packet(WizardrySource.SAGE_NEUTRAL.setId(), 0, 130));
    }

    @Test
    void preservesHostWarlockPotencyIndependentlyOfStockSets() {
        Map<String, IntegrationPolicy> policies = new LinkedHashMap<>();
        policies.put(WizardrySource.SAGE_NEUTRAL.setId(),
                new IntegrationPolicy(IntegrationMode.INTEGRATED, SourcePresentation.STOCK, true, false));
        policies.put(WizardrySource.WARLOCK_NEUTRAL.setId(),
                new IntegrationPolicy(IntegrationMode.INTEGRATED, SourcePresentation.ANCIENT_WARLOCK, true, false, 0.075f));
        ByteBuf buffer = Unpooled.buffer();
        try {
            new ModeMessage(policies).toBytes(buffer);
            ModeMessage decoded = new ModeMessage();
            decoded.fromBytes(buffer);
            assertEquals(SourcePresentation.STOCK, decoded.policyFor(WizardrySource.SAGE_NEUTRAL).presentation());
            IntegrationPolicy warlock = decoded.policyFor(WizardrySource.WARLOCK_NEUTRAL);
            assertEquals(SourcePresentation.ANCIENT_WARLOCK, warlock.presentation());
            assertEquals(0.075f, warlock.warlockPotency());
            assertTrue(warlock.canRemoveOriginal());
        } finally {
            buffer.release();
        }
    }

    @Test
    void preservesAuthorshipOfEachAetherMirrorIndependently() {
        for (int authored = 0; authored < 4; authored++) {
            IntegrationPolicy policy = new IntegrationPolicy(IntegrationMode.INTEGRATED, SourcePresentation.STOCK,
                    true, authored, 0);
            ByteBuf buffer = Unpooled.buffer();
            try {
                new ModeMessage(Collections.singletonMap(AetherSource.GRAVITITE.setId(), policy)).toBytes(buffer);
                ModeMessage received = new ModeMessage();
                received.fromBytes(buffer);
                assertEquals(authored, received.policyFor(AetherSource.GRAVITITE).authoredMirrors());
            } finally {
                buffer.release();
            }
        }
    }

    @Test
    void flameApplicabilityRoundTripsIndependentlyOfAuthoredFire() {
        IntegrationSet flame = DungeonAdditionsSource.FLAME;
        IntegrationPolicy policy = new IntegrationPolicy(IntegrationMode.INTEGRATED,
                SourcePresentation.FLAME_AMBITION_ONLY, true, 1, 0);
        ByteBuf buffer = Unpooled.buffer();
        try {
            new ModeMessage(Collections.singletonMap(flame.setId(), policy)).toBytes(buffer);
            ModeMessage received = new ModeMessage();
            received.fromBytes(buffer);
            IntegrationPolicy decoded = received.policyFor(flame);
            assertTrue(decoded.canRemoveOriginal());
            assertTrue(decoded.authoredMirror(flame, flame.bonusId()));
            assertFalse(decoded.authoredMirror(flame, DungeonAdditionsSource.FLAME_AMBITION_RANGE));
            assertEquals(Collections.singleton(DungeonAdditionsSource.FLAME_AMBITION_RANGE),
                    decoded.presentation().applicableMirrors(flame));
        } finally {
            buffer.release();
        }
        reject(packet(ScorpionSet.EARTH.setId(), 0, 130));
        reject(packet(flame.setId(), 0, 131));
        reject(packet(flame.setId(), 0, 130).setByte(0, 9));
    }

    @Test
    void synchronizesSeparateScaleCooldownsOnlyInIntegratedMode() {
        IntegrationSet scale = AncientBeastsSource.SCALE;
        for (IntegrationMode mode : IntegrationMode.values()) {
            for (ScaleCooldowns cooldowns : new ScaleCooldowns[] {ScaleCooldowns.verified(0, 405), null}) {
                IntegrationPolicy policy = new IntegrationPolicy(mode, SourcePresentation.STOCK,
                        mode != IntegrationMode.DISABLED, 1, 0, cooldowns);
                ByteBuf buffer = Unpooled.buffer();
                try {
                    new ModeMessage(Collections.singletonMap(scale.setId(), policy)).toBytes(buffer);
                    ModeMessage received = new ModeMessage();
                    received.fromBytes(buffer);
                    IntegrationPolicy decoded = received.policyFor(scale);
                    assertEquals(mode, decoded.mode());
                    assertTrue(decoded.authoredMirror(scale, AncientBeastsSource.HURT_MIRROR));
                    if (mode == IntegrationMode.INTEGRATED && cooldowns != null) {
                        assertEquals(0, decoded.scaleCooldowns().hurtTicks());
                        assertEquals(405, decoded.scaleCooldowns().interactionTicks());
                    } else {
                        assertNull(decoded.scaleCooldowns());
                    }
                } finally {
                    buffer.release();
                }
            }
        }
    }

    @Test
    void rejectsTruncatedOrUnrecognizedScaleCooldownRecords() {
        String scale = AncientBeastsSource.SCALE.setId();
        reject(packet(scale, IntegrationMode.INTEGRATED.ordinal(), 3));
        reject(packet(scale, IntegrationMode.INTEGRATED.ordinal(), 3).writeInt(200));
        reject(packet(scale, IntegrationMode.INTEGRATED.ordinal(), 3).writeInt(-1).writeInt(400));
        reject(packet(scale, IntegrationMode.INTEGRATED.ordinal(), 3).writeInt(-2).writeInt(-2));
        reject(packet(scale, IntegrationMode.INTEGRATED.ordinal(), 3).writeInt(200).writeInt(400).setByte(0, 10));
    }

    @Test
    void unknownOrInconsistentPacketsCannotAuthorizeRemoval() {
        reject(Unpooled.wrappedBuffer(new byte[] {1, 1}));
        reject(Unpooled.wrappedBuffer(new byte[] {2, 0}));
        reject(Unpooled.wrappedBuffer(new byte[] {3, 0}));
        reject(Unpooled.wrappedBuffer(new byte[] {4, 0}));
        reject(packet(ScorpionSet.EARTH.setId(), 0, 3).setByte(0, 5));
        reject(Unpooled.wrappedBuffer(new byte[] {ModeMessage.PROTOCOL, 100}));
        reject(Unpooled.wrappedBuffer(new byte[] {ModeMessage.PROTOCOL, 1, 97}));
        reject(packet("unknown:set", 0, 3));
        reject(packet(ScorpionSet.EARTH.setId(), 3, 3));
        reject(packet(ScorpionSet.EARTH.setId(), IntegrationMode.DISABLED.ordinal(), 3));
        reject(packet(ScorpionSet.EARTH.setId(), 0, 8));
        reject(packet(WizardrySource.SAGE_NEUTRAL.setId(), 0, 9));
        reject(packet(WizardrySource.SAGE_NEUTRAL.setId(), 0, 32));
        reject(packet(WizardrySource.SAGE_NEUTRAL.setId(), 0, 18).writeFloat(0.15f));
        reject(packet(WizardrySource.WARLOCK_NEUTRAL.setId(), 0, 19).writeFloat(0.15f));
        reject(packet(WizardrySource.WARLOCK_NEUTRAL.setId(), 0, 18));
        reject(packet(WizardrySource.WARLOCK_NEUTRAL.setId(), 0, 18).writeFloat(Float.NaN));
        reject(packet(WizardrySource.WARLOCK_NEUTRAL.setId(), 0, 18).writeFloat(Float.POSITIVE_INFINITY));
        reject(packet(ScorpionSet.EARTH.setId(), 0, 3).writeByte(0));
    }

    @Test
    void unavailableSourceAndMissingModesCannotEnableRemoval() {
        assertFalse(new IntegrationPolicy(IntegrationMode.HIDE_ORIGINAL_ONLY, SourcePresentation.UNAVAILABLE, true, false).canRemoveOriginal());
        assertFalse(new IntegrationPolicy(IntegrationMode.INTEGRATED, SourcePresentation.STOCK, false, false).canRemoveOriginal());
        assertNull(new ModeMessage().policyFor(ScorpionSet.EARTH));
    }

    @Test
    void modeParserKeepsMissingAndInvalidValuesDistinct() {
        assertEquals(IntegrationMode.INTEGRATED, IntegrationMode.parse(null));
        assertEquals(IntegrationMode.INTEGRATED, IntegrationMode.parse("Integrated"));
        assertEquals(IntegrationMode.HIDE_ORIGINAL_ONLY, IntegrationMode.parse(" hide original only "));
        assertEquals(IntegrationMode.DISABLED, IntegrationMode.parse("Disabled"));
        assertNull(IntegrationMode.parse("remove"));
        assertNull(IntegrationMode.parse(""));
    }

    private static ModeMessage message(IntegrationPolicy policy) {
        return new ModeMessage(Collections.singletonMap(ScorpionSet.EARTH.setId(), policy));
    }

    private static ByteBuf packet(String id, int mode, int flags) {
        byte[] bytes = id.getBytes(StandardCharsets.US_ASCII);
        return Unpooled.buffer().writeByte(ModeMessage.PROTOCOL).writeByte(1).writeByte(bytes.length).writeBytes(bytes)
                .writeByte(mode).writeByte(flags);
    }

    private static void reject(ByteBuf buffer) {
        try {
            ModeMessage received = message(new IntegrationPolicy(IntegrationMode.INTEGRATED, SourcePresentation.STOCK, true, true));
            received.fromBytes(buffer);
            assertNull(received.policyFor(ScorpionSet.EARTH));
            assertNull(received.policyFor(WizardrySource.SAGE_NEUTRAL));
            assertNull(received.policyFor(WizardrySource.WARLOCK_NEUTRAL));
            assertNull(received.policyFor(DungeonAdditionsSource.FLAME));
            assertNull(received.policyFor(AncientBeastsSource.SCALE));
            assertEquals(0, buffer.readableBytes());
        } finally {
            buffer.release();
        }
    }
}
