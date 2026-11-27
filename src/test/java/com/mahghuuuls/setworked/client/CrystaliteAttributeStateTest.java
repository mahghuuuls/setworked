package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.network.CrystaliteAttributeMessage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrystaliteAttributeStateTest {
    @Test
    void requiresFreshProofForAnotherViewerWorldOrTransport() {
        CrystaliteAttributeState state = new CrystaliteAttributeState();
        Object connection = new Object();
        Object reconnect = new Object();
        Object viewer = new Object();
        Object respawned = new Object();
        Object world = new Object();
        Object destination = new Object();
        long first = state.bind(connection, viewer, world);
        assertEquals(0, state.bind(connection, viewer, world));
        CrystaliteAttributeMessage absent = new CrystaliteAttributeMessage(22, 0, first, 4, false);
        state.accept(connection, connection, viewer, world, 22, 0, absent);
        assertTrue(state.confirmsAbsence(connection, viewer, world));
        assertFalse(state.confirmsAbsence(connection, respawned, world));
        assertFalse(state.confirmsAbsence(connection, viewer, destination));

        long second = state.bind(connection, respawned, destination);
        state.accept(connection, connection, respawned, destination, 22, -1, absent);
        state.accept(connection, connection, respawned, destination, 22, -1,
                new CrystaliteAttributeMessage(22, 0, second, 8, false));
        assertFalse(state.confirmsAbsence(connection, respawned, destination));
        state.accept(connection, connection, respawned, destination, 22, -1,
                new CrystaliteAttributeMessage(22, -1, second, 9, false));
        assertTrue(state.confirmsAbsence(connection, respawned, destination));

        state.disconnect(connection);
        long third = state.bind(reconnect, respawned, destination);
        state.accept(reconnect, connection, respawned, destination, 22, -1,
                new CrystaliteAttributeMessage(22, -1, third, 10, false));
        assertFalse(state.confirmsAbsence(reconnect, respawned, destination));
        state.accept(reconnect, reconnect, respawned, destination, 22, -1,
                new CrystaliteAttributeMessage(22, -1, third, 1, false));
        assertTrue(state.confirmsAbsence(reconnect, respawned, destination));
    }

    @Test
    void refusesAnUndeliveredProofForThePriorIncarnationOfTheSameEntity() {
        CrystaliteAttributeState state = new CrystaliteAttributeState();
        Object transport = new Object();
        Object world = new Object();
        Object player = new Object();
        Object respawnedPlayer = new Object();
        long first = state.bind(transport, player, world);
        state.accept(transport, transport, player, world, 12, 0,
                new CrystaliteAttributeMessage(12, 0, first, 1, true));
        CrystaliteAttributeMessage delayed = new CrystaliteAttributeMessage(12, 0, first, 2, false);
        long second = state.bind(transport, respawnedPlayer, world);
        state.accept(transport, transport, respawnedPlayer, world, 12, 0, delayed);
        assertFalse(state.confirmsAbsence(transport, respawnedPlayer, world));
        state.accept(transport, transport, respawnedPlayer, world, 12, 0,
                new CrystaliteAttributeMessage(12, 0, second, 3, false));
        assertTrue(state.confirmsAbsence(transport, respawnedPlayer, world));
    }

    @Test
    void newerPresenceAndMalformedProofDoNotReuseThePreviousAbsence() {
        CrystaliteAttributeState state = new CrystaliteAttributeState();
        Object transport = new Object();
        Object viewer = new Object();
        Object world = new Object();
        long token = state.bind(transport, viewer, world);
        CrystaliteAttributeMessage absent = new CrystaliteAttributeMessage(12, 0, token, 1, false);
        state.accept(transport, transport, viewer, world, 12, 0, absent);
        state.accept(transport, transport, viewer, world, 12, 0,
                new CrystaliteAttributeMessage(12, 0, token, 2, true));
        state.accept(transport, transport, viewer, world, 12, 0, absent);
        assertFalse(state.confirmsAbsence(transport, viewer, world));
        state.accept(transport, transport, viewer, world, 12, 0,
                new CrystaliteAttributeMessage(12, 0, token, 3, false));
        assertTrue(state.confirmsAbsence(transport, viewer, world));
        state.accept(transport, transport, viewer, world, 12, 0, new CrystaliteAttributeMessage());
        assertFalse(state.confirmsAbsence(transport, viewer, world));
    }
}
