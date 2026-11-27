package com.mahghuuuls.setworked.network;

import com.mahghuuuls.setworked.SetworkedMod;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public final class CrystaliteAttributeMessage implements IMessage {
    private static final int LENGTH = 26;
    private int entityId;
    private int dimension;
    private long viewerToken;
    private long revision;
    private int availability;

    public CrystaliteAttributeMessage() {
    }

    public CrystaliteAttributeMessage(int entityId, int dimension, long viewerToken, long revision, boolean present) {
        this.entityId = entityId;
        this.dimension = dimension;
        this.viewerToken = viewerToken;
        this.revision = revision;
        this.availability = present ? 2 : 1;
    }

    public boolean valid() {
        return viewerToken > 0 && revision > 0 && (availability == 1 || availability == 2);
    }

    public boolean confirmsAbsence() {
        return valid() && availability == 1;
    }

    public boolean identifies(int currentEntityId, int currentDimension) {
        return valid() && currentEntityId == entityId && currentDimension == dimension;
    }

    public long viewerToken() {
        return viewerToken;
    }

    public long revision() {
        return revision;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        availability = 0;
        viewerToken = 0;
        revision = 0;
        if (buffer.readableBytes() != LENGTH || buffer.readUnsignedByte() != ModeMessage.PROTOCOL) {
            return;
        }
        entityId = buffer.readInt();
        dimension = buffer.readInt();
        viewerToken = buffer.readLong();
        revision = buffer.readLong();
        availability = buffer.readUnsignedByte();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeByte(ModeMessage.PROTOCOL);
        buffer.writeInt(entityId);
        buffer.writeInt(dimension);
        buffer.writeLong(viewerToken);
        buffer.writeLong(revision);
        buffer.writeByte(availability);
    }

    public static final class Handler implements IMessageHandler<CrystaliteAttributeMessage, IMessage> {
        @Override
        public IMessage onMessage(CrystaliteAttributeMessage message, MessageContext context) {
            SetworkedMod.side.receiveCrystaliteAttribute(context.netHandler, message);
            return null;
        }
    }
}
