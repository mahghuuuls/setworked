package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.client.wizardry.JawmsDisplayRules;
import com.mahghuuuls.setworked.integration.IntegrationPolicy;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.network.ModeMessage;

import java.util.function.LongPredicate;

final class ClientModeSession {
    private Object transport;
    private ModeMessage snapshot;
    private Object jawmsTransport;
    private JawmsDisplayRules jawmsRules;

    boolean accept(Object current, Object sender, ModeMessage received) {
        if (sender == null || sender != current) {
            return false;
        }
        boolean newConnection = sender != transport;
        transport = sender;
        snapshot = received;
        return newConnection;
    }

    IntegrationPolicy policyFor(Object current, IntegrationSet set) {
        return current != null && current == transport && snapshot != null ? snapshot.policyFor(set) : null;
    }

    void acceptJawms(Object current, Object sender, JawmsDisplayRules received) {
        if (sender == null || sender != current) {
            return;
        }
        if (sender != jawmsTransport || received == null || jawmsRules == null
                || received.revision() > jawmsRules.revision()) {
            jawmsTransport = sender;
            jawmsRules = received;
        }
    }

    JawmsDisplayRules jawmsRules(Object current, LongPredicate effectiveRevision) {
        if (current == null || current != jawmsTransport || jawmsRules == null) {
            return null;
        }
        return effectiveRevision.test(jawmsRules.revision()) ? jawmsRules : null;
    }

    boolean forget(Object disconnected) {
        if (disconnected == null) {
            return false;
        }
        boolean hadMode = disconnected == transport;
        boolean hadJawms = disconnected == jawmsTransport;
        if (hadMode) {
            transport = null;
            snapshot = null;
        }
        if (hadJawms) {
            jawmsTransport = null;
            jawmsRules = null;
        }
        return hadMode || hadJawms;
    }
}
