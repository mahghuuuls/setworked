package com.mahghuuuls.setworked.network;

import com.mahghuuuls.setworked.SetworkedMod;
import com.mahghuuuls.setworked.integration.IntegrationMode;
import com.mahghuuuls.setworked.integration.IntegrationPolicy;
import com.mahghuuuls.setworked.integration.IntegrationCatalog;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.SourcePresentation;
import com.mahghuuuls.setworked.integration.ancientbeasts.AncientBeastsSource;
import com.mahghuuuls.setworked.integration.ancientbeasts.ScaleCooldowns;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ModeMessage implements IMessage {
    static final int PROTOCOL = 11;
    private static final int STOCK_SOURCE = 1;
    private static final int EQUIPMENT_VERIFIED = 2;
    private static final int AUTHORED_REPLACEMENT = 4;
    private static final int JAWMS_SAGE_SOURCE = 8;
    private static final int ANCIENT_WARLOCK_SOURCE = 16;
    private static final int SECOND_AUTHORED_MIRROR = 32;
    private static final int JAWMS_ANCIENT_SAGE_SOURCE = 64;
    private static final int FLAME_AMBITION_ONLY_SOURCE = 128;
    private static final int SOURCE_FLAGS = STOCK_SOURCE | JAWMS_SAGE_SOURCE | ANCIENT_WARLOCK_SOURCE
            | JAWMS_ANCIENT_SAGE_SOURCE | FLAME_AMBITION_ONLY_SOURCE;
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

    public ModeMessage withScaleCooldowns(ScaleCooldowns cooldowns) {
        if (cooldowns == null) {
            return this;
        }
        IntegrationPolicy scale = policyFor(AncientBeastsSource.SCALE);
        ModeMessage projected = new ModeMessage(policies);
        projected.policies.put(AncientBeastsSource.SCALE.setId(),
                new IntegrationPolicy(scale.mode(), scale.presentation(), scale.equipmentVerified(),
                        scale.authoredMirrors(), scale.warlockPotency(), cooldowns));
        return projected;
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
                if (set == null || decoded.containsKey(id) || modeIndex >= IntegrationMode.values().length
                        || Integer.bitCount(flags & SOURCE_FLAGS) > 1
                        || ((flags & SECOND_AUTHORED_MIRROR) != 0 && set.mirrors().size() < 2)
                        || (modeIndex == IntegrationMode.DISABLED.ordinal() && (flags & EQUIPMENT_VERIFIED) != 0)) {
                    return;
                }
                SourcePresentation presentation = presentation(flags & SOURCE_FLAGS);
                if (!presentation.appliesTo(set)) {
                    return;
                }
                float potency = presentation == SourcePresentation.ANCIENT_WARLOCK ? buffer.readFloat() : 0;
                if (!Float.isFinite(potency)) {
                    return;
                }
                int authored = ((flags & AUTHORED_REPLACEMENT) != 0 ? 1 : 0)
                        | ((flags & SECOND_AUTHORED_MIRROR) != 0 ? 2 : 0);
                IntegrationMode mode = IntegrationMode.values()[modeIndex];
                boolean equipmentVerified = (flags & EQUIPMENT_VERIFIED) != 0;
                ScaleCooldowns cooldowns = null;
                if (IntegrationPolicy.carriesScaleCooldowns(set, mode, presentation, equipmentVerified)) {
                    int hurtTicks = buffer.readInt();
                    int interactionTicks = buffer.readInt();
                    cooldowns = ScaleCooldowns.verified(hurtTicks, interactionTicks);
                    if (cooldowns == null && (hurtTicks != -1 || interactionTicks != -1)) {
                        return;
                    }
                }
                decoded.put(id, new IntegrationPolicy(mode, presentation, equipmentVerified, authored, potency, cooldowns));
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
                    | ((policy.authoredMirrors() & 1) != 0 ? AUTHORED_REPLACEMENT : 0)
                    | ((policy.authoredMirrors() & 2) != 0 ? SECOND_AUTHORED_MIRROR : 0));
            if (policy.presentation() == SourcePresentation.ANCIENT_WARLOCK) {
                buffer.writeFloat(policy.warlockPotency());
            }
            if (IntegrationPolicy.carriesScaleCooldowns(IntegrationCatalog.forSet(entry.getKey()), policy.mode(),
                    policy.presentation(), policy.equipmentVerified())) {
                ScaleCooldowns cooldowns = policy.scaleCooldowns();
                buffer.writeInt(cooldowns == null ? -1 : cooldowns.hurtTicks());
                buffer.writeInt(cooldowns == null ? -1 : cooldowns.interactionTicks());
            }
        }
    }

    private static SourcePresentation presentation(int flag) {
        switch (flag) {
            case STOCK_SOURCE:
                return SourcePresentation.STOCK;
            case JAWMS_SAGE_SOURCE:
                return SourcePresentation.JAWMS_SAGE;
            case JAWMS_ANCIENT_SAGE_SOURCE:
                return SourcePresentation.JAWMS_ANCIENT_SAGE;
            case ANCIENT_WARLOCK_SOURCE:
                return SourcePresentation.ANCIENT_WARLOCK;
            case FLAME_AMBITION_ONLY_SOURCE:
                return SourcePresentation.FLAME_AMBITION_ONLY;
            default:
                return SourcePresentation.UNAVAILABLE;
        }
    }

    private static int presentationFlag(SourcePresentation presentation) {
        switch (presentation) {
            case STOCK:
                return STOCK_SOURCE;
            case JAWMS_SAGE:
                return JAWMS_SAGE_SOURCE;
            case JAWMS_ANCIENT_SAGE:
                return JAWMS_ANCIENT_SAGE_SOURCE;
            case ANCIENT_WARLOCK:
                return ANCIENT_WARLOCK_SOURCE;
            case FLAME_AMBITION_ONLY:
                return FLAME_AMBITION_ONLY_SOURCE;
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
