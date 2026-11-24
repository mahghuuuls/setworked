package com.mahghuuuls.setworked.network;

import com.mahghuuuls.setworked.SetworkedMod;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public final class ModeMessage implements IMessage {
    private static final int PROTOCOL = 1;
    private static final int SOURCE_ENABLED = 1;
    private static final int MIRROR_ELIGIBLE = 2;
    private static final int AUTHORED_REPLACEMENT = 4;
    private static final int FLAGS = SOURCE_ENABLED | MIRROR_ELIGIBLE | AUTHORED_REPLACEMENT;

    private int flags;

    public ModeMessage() {
    }

    public ModeMessage(boolean sourceEnabled, boolean mirrorEligible, boolean authoredReplacement) {
        flags = (sourceEnabled ? SOURCE_ENABLED : 0) | (mirrorEligible ? MIRROR_ELIGIBLE : 0)
                | (authoredReplacement ? AUTHORED_REPLACEMENT : 0);
    }

    public boolean sourceEnabled() {
        return (flags & SOURCE_ENABLED) != 0;
    }

    public boolean mirrorEligible() {
        return (flags & MIRROR_ELIGIBLE) != 0;
    }

    public boolean authoredReplacement() {
        return (flags & AUTHORED_REPLACEMENT) != 0;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        flags = 0;
        if (buffer.readableBytes() == 2 && buffer.readUnsignedByte() == PROTOCOL) {
            int received = buffer.readUnsignedByte();
            if ((received & ~FLAGS) == 0 && ((received & MIRROR_ELIGIBLE) == 0 || (received & SOURCE_ENABLED) != 0)) {
                flags = received;
            }
        }
        buffer.skipBytes(buffer.readableBytes());
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeByte(PROTOCOL);
        buffer.writeByte(flags);
    }

    public static final class Handler implements IMessageHandler<ModeMessage, IMessage> {
        @Override
        public IMessage onMessage(ModeMessage message, MessageContext context) {
            SetworkedMod.side.receivePolicy(context.netHandler, message);
            return null;
        }
    }
}
