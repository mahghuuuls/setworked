package com.mahghuuuls.setworked.network;

import com.mahghuuuls.setworked.SetworkedMod;
import com.mahghuuuls.setworked.integration.IntegrationMode;
import com.mahghuuuls.setworked.integration.IntegrationPolicy;
import com.mahghuuuls.setworked.integration.IntegrationCatalog;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.SourcePresentation;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ModeMessage implements IMessage {
    private static final int PROTOCOL = 4;
    private static final int STOCK_SOURCE = 1;
    private static final int EQUIPMENT_VERIFIED = 2;
    private static final int AUTHORED_REPLACEMENT = 4;
    private static final int JAWMS_SAGE_SOURCE = 8;
    private static final int FLAGS = STOCK_SOURCE | EQUIPMENT_VERIFIED | AUTHORED_REPLACEMENT | JAWMS_SAGE_SOURCE;
    private static final int MAX_ID_LENGTH = 96;

    private Map<String, IntegrationPolicy> policies = Collections.emptyMap();

    public ModeMessage() {
    }

    public ModeMessage(Map<String, IntegrationPolicy> policies) {
        this.policies = new LinkedHashMap<>();
        for (IntegrationSet set : IntegrationCatalog.ALL) {
            IntegrationPolicy policy = policies.get(set.setId());
            if (policy != null) {
                this.policies.put(set.setId(), policy);
            }
        }
    }

    public IntegrationPolicy policyFor(IntegrationSet set) {
        return policies.get(set.setId());
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        policies = Collections.emptyMap();
        try {
            if (buffer.readableBytes() < 2 || buffer.readUnsignedByte() != PROTOCOL) {
                return;
            }
            int count = buffer.readUnsignedByte();
            if (count > IntegrationCatalog.ALL.size()) {
                return;
            }
            Map<String, IntegrationPolicy> decoded = new LinkedHashMap<>();
            for (int index = 0; index < count; index++) {
                int length = buffer.readUnsignedByte();
                if (length == 0 || length > MAX_ID_LENGTH || buffer.readableBytes() < length + 2) {
                    return;
                }
                String id = buffer.toString(buffer.readerIndex(), length, StandardCharsets.US_ASCII);
                buffer.skipBytes(length);
                int modeIndex = buffer.readUnsignedByte();
                int flags = buffer.readUnsignedByte();
                IntegrationSet set = IntegrationCatalog.forSet(id);
                boolean stock = (flags & STOCK_SOURCE) != 0;
                boolean jawms = (flags & JAWMS_SAGE_SOURCE) != 0;
                if (set == null || decoded.containsKey(id) || modeIndex >= IntegrationMode.values().length
                        || (flags & ~FLAGS) != 0
                        || (jawms && (stock || !SourcePresentation.JAWMS_SAGE.appliesTo(set)))
                        || (modeIndex == IntegrationMode.DISABLED.ordinal() && (flags & EQUIPMENT_VERIFIED) != 0)) {
                    return;
                }
                SourcePresentation presentation = SourcePresentation.UNAVAILABLE;
                if (stock) {
                    presentation = SourcePresentation.STOCK;
                } else if (jawms) {
                    presentation = SourcePresentation.JAWMS_SAGE;
                }
                decoded.put(id, new IntegrationPolicy(IntegrationMode.values()[modeIndex], presentation,
                        (flags & EQUIPMENT_VERIFIED) != 0,
                        (flags & AUTHORED_REPLACEMENT) != 0));
            }
            if (!buffer.isReadable()) {
                policies = decoded;
            }
        } catch (IndexOutOfBoundsException truncated) {
            // An incomplete record cannot authorize a native tooltip edit.
        } finally {
            buffer.skipBytes(buffer.readableBytes());
        }
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeByte(PROTOCOL);
        buffer.writeByte(policies.size());
        for (Map.Entry<String, IntegrationPolicy> entry : policies.entrySet()) {
            byte[] id = entry.getKey().getBytes(StandardCharsets.US_ASCII);
            IntegrationPolicy policy = entry.getValue();
            buffer.writeByte(id.length);
            buffer.writeBytes(id);
            buffer.writeByte(policy.mode().ordinal());
            buffer.writeByte(presentationFlag(policy.presentation())
                    | (policy.equipmentVerified() ? EQUIPMENT_VERIFIED : 0)
                    | (policy.authoredReplacement() ? AUTHORED_REPLACEMENT : 0));
        }
    }

    private static int presentationFlag(SourcePresentation presentation) {
        switch (presentation) {
            case STOCK:
                return STOCK_SOURCE;
            case JAWMS_SAGE:
                return JAWMS_SAGE_SOURCE;
            default:
                return 0;
        }
    }

    public static final class Handler implements IMessageHandler<ModeMessage, IMessage> {
        @Override
        public IMessage onMessage(ModeMessage message, MessageContext context) {
            SetworkedMod.side.receivePolicy(context.netHandler, message);
            return null;
        }
    }
}
