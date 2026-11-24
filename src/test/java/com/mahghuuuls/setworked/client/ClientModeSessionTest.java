package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.integration.IntegrationMode;
import com.mahghuuuls.setworked.integration.IntegrationPolicy;
import com.mahghuuuls.setworked.integration.mocreatures.ScorpionSet;
import com.mahghuuuls.setworked.network.ModeMessage;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientModeSessionTest {
    @Test
    void previousModesAndLatePacketsCannotReachANewConnection() {
        ClientModeSession session = new ClientModeSession();
        Object first = new Object();
        Object second = new Object();
        ModeMessage integrated = policy(IntegrationMode.INTEGRATED);
        ModeMessage hideOnly = policy(IntegrationMode.HIDE_ORIGINAL_ONLY);

        assertTrue(session.accept(first, first, integrated));
        assertEquals(IntegrationMode.INTEGRATED, session.policyFor(first, ScorpionSet.EARTH).mode());
        assertNull(session.policyFor(second, ScorpionSet.EARTH));
        assertFalse(session.accept(second, first, integrated));
        assertNull(session.policyFor(second, ScorpionSet.EARTH));

        assertTrue(session.accept(second, second, hideOnly));
        assertFalse(session.accept(second, first, integrated));
        assertFalse(session.forget(first));
        assertEquals(IntegrationMode.HIDE_ORIGINAL_ONLY, session.policyFor(second, ScorpionSet.EARTH).mode());
        assertTrue(session.forget(second));
        assertNull(session.policyFor(second, ScorpionSet.EARTH));
    }

    private static ModeMessage policy(IntegrationMode mode) {
        return new ModeMessage(Collections.singletonMap(ScorpionSet.EARTH.setId(),
                new IntegrationPolicy(mode, true, true, false)));
    }
}
