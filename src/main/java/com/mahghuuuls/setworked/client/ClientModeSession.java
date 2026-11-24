package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.integration.IntegrationPolicy;
import com.mahghuuuls.setworked.integration.mocreatures.ScorpionSet;
import com.mahghuuuls.setworked.network.ModeMessage;

final class ClientModeSession {
    private Object transport;
    private ModeMessage snapshot;

    boolean accept(Object current, Object sender, ModeMessage received) {
        if (sender == null || sender != current) {
            return false;
        }
        boolean newConnection = sender != transport;
        transport = sender;
        snapshot = received;
        return newConnection;
    }

    IntegrationPolicy policyFor(Object current, ScorpionSet set) {
        return current != null && current == transport && snapshot != null ? snapshot.policyFor(set) : null;
    }

    boolean forget(Object disconnected) {
        if (disconnected == null || disconnected != transport) {
            return false;
        }
        transport = null;
        snapshot = null;
        return true;
    }
}
