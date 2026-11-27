package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.network.CrystaliteAttributeMessage;

final class CrystaliteAttributeState {
    private Object transport;
    private Object viewer;
    private Object world;
    private long viewerToken;
    private long revision;
    private boolean absent;

    long bind(Object current, Object currentViewer, Object currentWorld) {
        if (current == null || currentViewer == null || currentWorld == null
                || matches(current, currentViewer, currentWorld)) {
            return 0;
        }
        transport = current;
        viewer = currentViewer;
        world = currentWorld;
        revision = 0;
        absent = false;
        // A respawn can reuse the previous entity ID, dimension and transport.
        return ++viewerToken;
    }

    void accept(Object current, Object sender, Object currentViewer, Object currentWorld, int entityId, int dimension,
                CrystaliteAttributeMessage message) {
        if (sender == null || sender != current || !matches(current, currentViewer, currentWorld)) {
            return;
        }
        if (!message.valid()) {
            absent = false;
        } else if (message.viewerToken() == viewerToken && message.identifies(entityId, dimension)
                && message.revision() > revision) {
            revision = message.revision();
            absent = message.confirmsAbsence();
        }
    }

    boolean confirmsAbsence(Object current, Object currentViewer, Object currentWorld) {
        return absent && matches(current, currentViewer, currentWorld);
    }

    private boolean matches(Object current, Object currentViewer, Object currentWorld) {
        return transport == current && viewer == currentViewer && world == currentWorld;
    }

    void disconnect(Object disconnected) {
        if (disconnected == transport) {
            transport = null;
            viewer = null;
            world = null;
            revision = 0;
            absent = false;
        }
    }
}
