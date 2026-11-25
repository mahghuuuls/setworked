package com.mahghuuuls.setworked.network;

import com.mahghuuuls.setworked.integration.IntegrationMode;
import com.mahghuuuls.setworked.integration.IntegrationPolicy;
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
                message(new IntegrationPolicy(mode, true, verified, true)).toBytes(buffer);
                ModeMessage received = new ModeMessage();
                received.fromBytes(buffer);
                IntegrationPolicy earth = received.policyFor(ScorpionSet.EARTH);
                assertEquals(mode, earth.mode());
                assertTrue(earth.sourceReady());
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
        policies.put(ScorpionSet.EARTH.setId(), new IntegrationPolicy(IntegrationMode.INTEGRATED, true, true, false));
        policies.put(WizardrySource.SAGE_NEUTRAL.setId(),
                new IntegrationPolicy(IntegrationMode.HIDE_ORIGINAL_ONLY, true, true, true));
        ByteBuf buffer = Unpooled.buffer();
        try {
            new ModeMessage(policies).toBytes(buffer);
            ModeMessage decoded = new ModeMessage();
            decoded.fromBytes(buffer);
            assertEquals(IntegrationMode.INTEGRATED, decoded.policyFor(ScorpionSet.EARTH).mode());
            IntegrationPolicy sage = decoded.policyFor(WizardrySource.SAGE_NEUTRAL);
            assertEquals(IntegrationMode.HIDE_ORIGINAL_ONLY, sage.mode());
            assertTrue(sage.canRemoveOriginal());
            assertTrue(sage.authoredReplacement());
        } finally {
            buffer.release();
        }
    }

    @Test
    void unknownOrInconsistentPacketsCannotAuthorizeRemoval() {
        reject(Unpooled.wrappedBuffer(new byte[] {1, 1}));
        reject(Unpooled.wrappedBuffer(new byte[] {2, 0}));
        reject(Unpooled.wrappedBuffer(new byte[] {3, 100}));
        reject(Unpooled.wrappedBuffer(new byte[] {3, 1, 97}));
        reject(packet("unknown:set", 0, 3));
        reject(packet(ScorpionSet.EARTH.setId(), 3, 3));
        reject(packet(ScorpionSet.EARTH.setId(), IntegrationMode.DISABLED.ordinal(), 3));
        reject(packet(ScorpionSet.EARTH.setId(), 0, 8));
        reject(packet(ScorpionSet.EARTH.setId(), 0, 3).writeByte(0));
    }

    @Test
    void unavailableSourceAndMissingModesCannotEnableRemoval() {
        assertFalse(new IntegrationPolicy(IntegrationMode.HIDE_ORIGINAL_ONLY, false, true, false).canRemoveOriginal());
        assertFalse(new IntegrationPolicy(IntegrationMode.INTEGRATED, true, false, false).canRemoveOriginal());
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
        return Unpooled.buffer().writeByte(3).writeByte(1).writeByte(bytes.length).writeBytes(bytes)
                .writeByte(mode).writeByte(flags);
    }

    private static void reject(ByteBuf buffer) {
        try {
            ModeMessage received = message(new IntegrationPolicy(IntegrationMode.INTEGRATED, true, true, true));
            received.fromBytes(buffer);
            assertNull(received.policyFor(ScorpionSet.EARTH));
            assertEquals(0, buffer.readableBytes());
        } finally {
            buffer.release();
        }
    }
}
