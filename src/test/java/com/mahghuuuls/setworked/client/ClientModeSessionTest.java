package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.client.wizardry.JawmsRulesFixture;
import com.mahghuuuls.setworked.integration.IntegrationMode;
import com.mahghuuuls.setworked.integration.IntegrationPolicy;
import com.mahghuuuls.setworked.integration.SourcePresentation;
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

    @Test
    void providerRulesCanArriveBeforeModeButAreBoundToCurrentTransportAndRevision() {
        ClientModeSession session = new ClientModeSession();
        Object first = new Object();
        Object second = new Object();
        session.acceptJawms(first, first, JawmsRulesFixture.revision(4));
        assertEquals(4, session.jawmsRules(first, revision -> revision == 4).revision());
        session.accept(first, first, policy(IntegrationMode.INTEGRATED));
        session.acceptJawms(first, first, JawmsRulesFixture.revision(3));
        assertEquals(4, session.jawmsRules(first, revision -> revision == 4).revision());
        assertNull(session.jawmsRules(first, revision -> revision == 3));
        assertNull(session.jawmsRules(second, ignored -> true));
        session.acceptJawms(second, first, JawmsRulesFixture.revision(99));
        assertNull(session.jawmsRules(second, ignored -> true));
        session.acceptJawms(second, second, JawmsRulesFixture.revision(1));
        assertEquals(1, session.jawmsRules(second, revision -> revision == 1).revision());
        assertTrue(session.forget(first));
        assertEquals(1, session.jawmsRules(second, revision -> revision == 1).revision());
        session.acceptJawms(second, second, null);
        assertNull(session.jawmsRules(second, ignored -> true));
    }

    @Test
    void equalRevisionsFromDifferentServersCannotAuthorizeThePreviousServersPoints() {
        ClientModeSession session = new ClientModeSession();
        Object first = new Object();
        Object second = new Object();
        session.acceptJawms(first, first, JawmsRulesFixture.revision(1, 20));
        assertEquals("20", session.jawmsRules(first, revision -> revision == 1).displayPoints());
        session.acceptJawms(second, first, JawmsRulesFixture.revision(2, 20));
        assertNull(session.jawmsRules(second, revision -> revision == 1));

        session.acceptJawms(second, second, JawmsRulesFixture.revision(1, 35));
        assertNull(session.jawmsRules(second, revision -> revision == 2));
        session.acceptJawms(second, first, JawmsRulesFixture.revision(1, 20));
        assertEquals("35", session.jawmsRules(second, revision -> revision == 1).displayPoints());
    }

    private static ModeMessage policy(IntegrationMode mode) {
        return new ModeMessage(Collections.singletonMap(ScorpionSet.EARTH.setId(),
                new IntegrationPolicy(mode, SourcePresentation.STOCK, true, false)));
    }
}
