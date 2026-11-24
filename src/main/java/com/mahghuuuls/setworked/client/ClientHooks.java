package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.SideHooks;
import com.mahghuuuls.setworked.network.ModeMessage;
import com.mahghuuuls.setworks.client.TooltipHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.INetHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import org.apache.logging.log4j.LogManager;

public final class ClientHooks extends SideHooks {
    /** Added only when the transformed handler calls the renderer redirect. */
    public interface TooltipBridgeInstalled {
    }

    private static NetHandlerPlayClient policyConnection;
    private static ModeMessage policy;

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
        Minecraft minecraft = Minecraft.getMinecraft();
        minecraft.addScheduledTask(() -> {
            if (minecraft.getConnection() != null && minecraft.getConnection() == connection) {
                if (policyConnection != connection) {
                    TooltipCoordinator.INSTANCE.reset();
                }
                policyConnection = minecraft.getConnection();
                policy = received;
            }
        });
    }

    static ModeMessage policy() {
        NetHandlerPlayClient current = Minecraft.getMinecraft().getConnection();
        return current != null && current == policyConnection ? policy : null;
    }

    @SubscribeEvent
    public void disconnected(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            if (policyConnection != null && policyConnection.getNetworkManager() == event.getManager()) {
                policyConnection = null;
                policy = null;
                TooltipCoordinator.INSTANCE.reset();
            }
        });
    }
}
