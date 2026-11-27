package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.SideHooks;
import com.mahghuuuls.setworked.client.wizardry.JawmsDisplayRules;
import com.mahghuuuls.setworked.client.wizardry.JawmsRulesPacket;
import com.mahghuuuls.setworked.compat.setworks.ParentEvaluation;
import com.mahghuuuls.setworked.integration.IntegrationPolicy;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.aether.AetherSource;
import com.mahghuuuls.setworked.integration.ancientbeasts.AncientBeastsSource;
import com.mahghuuuls.setworked.integration.betterend.BetterEndSource;
import com.mahghuuuls.setworked.integration.shipwrecks.ShipwrecksSource;
import com.mahghuuuls.setworked.integration.wizardry.JewelsSource;
import com.mahghuuuls.setworked.network.ModeMessage;
import com.mahghuuuls.setworks.client.TooltipHandler;
import com.mahghuuuls.setworks.client.ClientStore;
import com.mahghuuuls.setworks.network.DisplaySnapshot;
import com.mahghuuuls.setworks.network.DisplayState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.INetHandler;
import net.minecraft.network.NetworkManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import org.apache.logging.log4j.LogManager;

public final class ClientHooks extends SideHooks {
    /** Added only when the transformed handler calls the renderer redirect. */
    public interface TooltipBridgeInstalled {
    }

    private static final ClientModeSession SESSION = new ClientModeSession();
    private static final CurrentDisplayState DISPLAY = new CurrentDisplayState();
    private static boolean aetherTooltipSource;
    private static boolean jewelsProfileSupported;
    private static boolean cqrTooltipSource;
    private static boolean endExpansionTooltipSource;
    private static boolean betterEndTooltipSource;
    private static boolean ancientBeastsTooltipSource;
    private static boolean dungeonAdditionsTooltipSource;
    private static boolean shipwrecksTooltipSource;
    private static boolean stygianTooltipSource;

    @Override
    public boolean installClientBridge() {
        if (!TooltipBridgeInstalled.class.isAssignableFrom(TooltipHandler.class)) {
            return false;
        }
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(TooltipCoordinator.INSTANCE);
        jewelsProfileSupported = JewelsSource.clientProfileSupported();
        LogManager.getLogger("Setworked").info("Verified the Setworks tooltip interceptor");
        return true;
    }

    @Override
    public void setAetherTooltipSource(boolean verified) {
        aetherTooltipSource = verified;
    }

    @Override
    public void setCqrTooltipSource(boolean verified) {
        cqrTooltipSource = verified;
    }

    @Override
    public void setEndExpansionTooltipSource(boolean verified) {
        endExpansionTooltipSource = verified;
    }

    @Override
    public void setBetterEndTooltipSource(boolean verified) {
        betterEndTooltipSource = verified;
    }

    @Override
    public void setAncientBeastsTooltipSource(boolean verified) {
        ancientBeastsTooltipSource = verified;
    }

    @Override
    public void setDungeonAdditionsTooltipSource(boolean verified) {
        dungeonAdditionsTooltipSource = verified;
    }

    @Override
    public void setShipwrecksTooltipSource(boolean verified) {
        shipwrecksTooltipSource = verified;
    }

    @Override
    public void setStygianTooltipSource(boolean verified) {
        stygianTooltipSource = verified;
    }

    static boolean verifiedStygianTooltipSource() {
        return stygianTooltipSource;
    }

    static boolean verifiedDungeonAdditionsTooltipSource() {
        return dungeonAdditionsTooltipSource;
    }

    static boolean verifiedEndExpansionTooltipSource() {
        return endExpansionTooltipSource;
    }

    static boolean verifiedCqrTooltipSource() {
        return cqrTooltipSource;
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

    static int currentJewelsCount() {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (!jewelsProfileSupported
                || (minecraft.isIntegratedServerRunning() && !ParentEvaluation.integratedJewelsSettingsAvailable())) {
            return -1;
        }
        return currentEquipmentCount(JewelsSource.SET);
    }

    static int currentEquipmentCount(IntegrationSet set) {
        ClientStore store = ClientStore.get();
        return DISPLAY.matchedCount(currentTransport(Minecraft.getMinecraft()), store.snapshot(), store.state(), set.setId());
    }

    static boolean verifiedAbsent(IntegrationSet set, ItemTooltipEvent event) {
        boolean localSource = AetherSource.MOD_ID.equals(set.source()) && aetherTooltipSource
                || set == BetterEndSource.CRYSTALITE && betterEndTooltipSource
                || set == AncientBeastsSource.SCALE && ancientBeastsTooltipSource
                || set == ShipwrecksSource.DIVING_SUIT && shipwrecksTooltipSource;
        if (!localSource) {
            return false;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        // The source profiles qualify the player's inventory and its HEI overlay.
        return minecraft.player != null && event.getEntityPlayer() == minecraft.player
                && minecraft.currentScreen != null && minecraft.currentScreen.getClass() == GuiInventory.class
                && !GuiScreen.isShiftKeyDown() && !GuiScreen.isCtrlKeyDown() && !GuiScreen.isAltKeyDown();
    }

    public static void observeParentSnapshot(NetHandlerPlayClient connection, DisplaySnapshot snapshot) {
        NetworkManager sender = connection.getNetworkManager();
        Minecraft minecraft = Minecraft.getMinecraft();
        minecraft.addScheduledTask(() -> DISPLAY.acceptDefinition(currentTransport(minecraft), sender, snapshot));
    }

    public static void observeParentState(NetHandlerPlayClient connection, DisplayState state) {
        NetworkManager sender = connection.getNetworkManager();
        Minecraft minecraft = Minecraft.getMinecraft();
        minecraft.addScheduledTask(() -> DISPLAY.acceptState(currentTransport(minecraft), sender, state));
    }

    @SubscribeEvent
    public void sourceSettingsCommitted(ConfigChangedEvent.PostConfigChangedEvent event) {
        String mod = event.getModID();
        if ("ebwizardry".equals(mod) || JewelsSource.MOD_ID.equals(mod)) {
            ParentEvaluation.refreshJewelsSettings();
        } else if (AetherSource.BRIDGE_MOD_ID.equals(mod)) {
            ParentEvaluation.refreshAetherSettings();
        }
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
            DISPLAY.disconnect(event.getManager());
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
