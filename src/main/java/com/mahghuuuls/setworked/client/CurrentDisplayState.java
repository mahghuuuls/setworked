package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworks.network.DisplaySnapshot;
import com.mahghuuuls.setworks.network.DisplayState;

/** Binds the parent's accepted definition and player state to the packet transport. */
final class CurrentDisplayState {
    private Object definitionTransport;
    private DisplaySnapshot definition;
    private Object stateTransport;
    private DisplayState state;

    void acceptDefinition(Object current, Object sender, DisplaySnapshot snapshot) {
        if (sender != null && sender == current) {
            if (definitionTransport == sender && definition != snapshot) {
                stateTransport = null;
                state = null;
            }
            definitionTransport = sender;
            definition = snapshot;
        }
    }

    void acceptState(Object current, Object sender, DisplayState received) {
        if (sender != null && sender == current) {
            stateTransport = sender;
            state = received;
        }
    }

    int matchedCount(Object current, DisplaySnapshot snapshot, DisplayState parentState, String id) {
        if (current == null || current != definitionTransport || current != stateTransport
                || definition == null || definition.set(id) == null || definition.set(id) != snapshot.set(id)
                || state != parentState || !state.allSatisfiedPieces().containsKey(id)) {
            return -1;
        }
        return state.count(id);
    }

    void disconnect(Object transport) {
        if (transport == definitionTransport) {
            definitionTransport = null;
            definition = null;
        }
        if (transport == stateTransport) {
            stateTransport = null;
            state = null;
        }
    }
}
