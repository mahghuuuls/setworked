package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.SideHooks;
import com.mahghuuuls.setworked.client.wizardry.JawmsDisplayRules;
import com.mahghuuuls.setworked.client.wizardry.JawmsRulesPacket;
import com.mahghuuuls.setworked.integration.IntegrationPolicy;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.network.ModeMessage;
import com.mahghuuuls.setworks.client.TooltipHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.INetHandler;
import net.minecraft.network.NetworkManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import org.apache.logging.log4j.LogManager;

public final class ClientHooks extends SideHooks {
    /** Added only when the transformed handler calls the renderer redirect. */
    public interface TooltipBridgeInstalled {
    }

    private static final ClientModeSession SESSION = new ClientModeSession();

    @Override
    public boolean installClientBridge() {
        if (!TooltipBridgeInstalled.class.isAssignableFrom(TooltipHandler.class)) {
            return false;
        }
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(TooltipCoordinator.INSTANCE);
        LogManager.getLogger("Setworked").info("Verified the Setworks tooltip interceptor");
        return true;
    }

    @Override
    public void receivePolicy(INetHandler connection, ModeMessage received) {
        if (!(connection instanceof NetHandlerPlayClient)) {
            return;
        }
        NetworkManager sender = ((NetHandlerPlayClient) connection).getNetworkManager();
        Minecraft minecraft = Minecraft.getMinecraft();
        minecraft.addScheduledTask(() -> {
            if (SESSION.accept(currentTransport(minecraft), sender, received)) {
                TooltipCoordinator.INSTANCE.reset();
            }
        });
    }

    static IntegrationPolicy policy(IntegrationSet set) {
        return SESSION.policyFor(currentTransport(Minecraft.getMinecraft()), set);
    }

    public static void receiveJawmsRules(INetHandler connection, IMessage message) {
        if (!(connection instanceof NetHandlerPlayClient)) {
            return;
        }
        NetworkManager sender = ((NetHandlerPlayClient) connection).getNetworkManager();
        Minecraft minecraft = Minecraft.getMinecraft();
        minecraft.addScheduledTask(() -> {
            NetworkManager current = currentTransport(minecraft);
            if (current == sender) {
                SESSION.acceptJawms(current, sender, JawmsRulesPacket.read(message));
            }
        });
    }

    static JawmsDisplayRules jawmsRules() {
        return SESSION.jawmsRules(currentTransport(Minecraft.getMinecraft()), JawmsRulesPacket::matchesEffectiveRevision);
    }

    @SubscribeEvent
    public void disconnected(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            if (SESSION.forget(event.getManager())) {
                TooltipCoordinator.INSTANCE.reset();
            }
        });
    }

    private static NetworkManager currentTransport(Minecraft minecraft) {
        NetHandlerPlayClient connection = minecraft.getConnection();
        return connection == null ? null : connection.getNetworkManager();
    }
}
