package com.mahghuuuls.setworked.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrystaliteAttributeMessageTest {
    @Test
    void encodesOnlyTheBoundedViewerFact() {
        for (boolean present : new boolean[] {false, true}) {
            ByteBuf buffer = Unpooled.buffer();
            new CrystaliteAttributeMessage(230, -1, 5, 6, present).toBytes(buffer);
            assertEquals(26, buffer.readableBytes());
            CrystaliteAttributeMessage decoded = new CrystaliteAttributeMessage();
            decoded.fromBytes(buffer);
            assertTrue(decoded.identifies(230, -1));
            assertFalse(decoded.identifies(230, 0));
            assertFalse(decoded.identifies(231, -1));
            assertEquals(!present, decoded.confirmsAbsence());
            assertEquals(5, decoded.viewerToken());
            assertEquals(6, decoded.revision());
        }
    }

    @Test
    void rejectsTruncatedTrailingAndUnknownWireValues() {
        ByteBuf valid = Unpooled.buffer();
        new CrystaliteAttributeMessage(230, -1, 5, 6, false).toBytes(valid);
        CrystaliteAttributeMessage decoded = new CrystaliteAttributeMessage();
        decoded.fromBytes(valid.copy());
        assertTrue(decoded.confirmsAbsence());
        ByteBuf oldProtocol = valid.copy().setByte(0, ModeMessage.PROTOCOL - 1);
        ByteBuf unknownAvailability = valid.copy().setByte(25, 3);
        for (ByteBuf malformed : new ByteBuf[] {valid.slice(0, 25), valid.copy().writeByte(0),
                oldProtocol, unknownAvailability, valid.copy().setLong(9, 0), valid.copy().setLong(17, 0)}) {
            decoded.fromBytes(malformed);
            assertFalse(decoded.valid());
            assertFalse(decoded.confirmsAbsence());
        }
    }

    @Test
    void requestCarriesOnlyAVersionAndPositiveViewerToken() {
        ByteBuf valid = Unpooled.buffer();
        new CrystaliteViewerRequest(45).toBytes(valid);
        assertEquals(9, valid.readableBytes());
        CrystaliteViewerRequest decoded = new CrystaliteViewerRequest();
        decoded.fromBytes(valid.copy());
        assertEquals(45, decoded.viewerToken());
        for (ByteBuf malformed : new ByteBuf[] {valid.slice(0, 8), valid.copy().writeByte(0),
                valid.copy().setByte(0, ModeMessage.PROTOCOL - 1), valid.copy().setLong(1, -1)}) {
            decoded.fromBytes(malformed);
            assertTrue(decoded.viewerToken() <= 0);
        }
    }
}
