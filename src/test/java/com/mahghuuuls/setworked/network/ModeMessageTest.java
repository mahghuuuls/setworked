package com.mahghuuuls.setworked.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModeMessageTest {
    @Test
    void preservesTheAuthoritativeFlags() {
        ByteBuf buffer = Unpooled.buffer();
        try {
            new ModeMessage(true, true, false).toBytes(buffer);
            ModeMessage received = new ModeMessage();
            received.fromBytes(buffer);
            assertTrue(received.sourceEnabled());
            assertTrue(received.mirrorEligible());
            assertFalse(received.authoredReplacement());
            assertEquals(0, buffer.readableBytes());
        } finally {
            buffer.release();
        }
    }

    @Test
    void unknownOrInconsistentPacketsCannotAuthorizeRemoval() {
        reject(new byte[] {2, 7});
        reject(new byte[] {1, 8});
        reject(new byte[] {1, 2});
        reject(new byte[] {1, 3, 0});
        reject(new byte[] {1});
    }

    private static void reject(byte[] bytes) {
        ByteBuf buffer = Unpooled.wrappedBuffer(bytes);
        try {
            ModeMessage received = new ModeMessage(true, true, true);
            received.fromBytes(buffer);
            assertFalse(received.sourceEnabled());
            assertFalse(received.mirrorEligible());
            assertFalse(received.authoredReplacement());
            assertEquals(0, buffer.readableBytes());
        } finally {
            buffer.release();
        }
    }
}
