package com.mahghuuuls.setworked.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

public final class CrystaliteViewerRequest implements IMessage {
    private long viewerToken;

    public CrystaliteViewerRequest() {
    }

    public CrystaliteViewerRequest(long viewerToken) {
        this.viewerToken = viewerToken;
    }

    public long viewerToken() {
        return viewerToken;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        viewerToken = 0;
        if (buffer.readableBytes() == 9 && buffer.readUnsignedByte() == ModeMessage.PROTOCOL) {
            viewerToken = buffer.readLong();
        }
        buffer.skipBytes(buffer.readableBytes());
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeByte(ModeMessage.PROTOCOL);
        buffer.writeLong(viewerToken);
    }
}
