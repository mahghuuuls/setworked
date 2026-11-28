package com.mahghuuuls.setworked;

import com.mahghuuuls.setworked.integration.ServerIntegrations;
import com.mahghuuuls.setworked.integration.IntegrationMode;
import com.mahghuuuls.setworked.integration.IntegrationPolicy;
import com.mahghuuuls.setworked.integration.ancientbeasts.AncientBeastsSource;
import com.mahghuuuls.setworked.integration.betterend.BetterEndSource;
import com.mahghuuuls.setworked.mixin.TooltipMixins;
import com.mahghuuuls.setworked.network.CrystaliteAttributeMessage;
import com.mahghuuuls.setworked.network.CrystaliteViewerRequest;
import com.mahghuuuls.setworked.network.ModeMessage;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerAboutToStartEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.NetworkCheckHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Map;
import java.util.WeakHashMap;

@Mod(
        modid = Tags.MOD_ID,
        name = Tags.MOD_NAME,
        version = Tags.VERSION,
        acceptedMinecraftVersions = "[1.12.2]",
        dependencies = "required-after:setworks@[1.1.0,);required-after:mixinbooter@[12.1,);"
                + "after:mocreatures;after:ebwizardry;after:ancientspellcraft;after:aether_legacy;after:aether_baubles;"
                + "after:cqrepoured;after:ee;after:betterendforge;after:ancientbeasts;after:da;after:shipwrecks_winslow;after:stygian",
        useMetadata = false
)
public final class SetworkedMod {
    @SidedProxy(clientSide = "com.mahghuuuls.setworked.client.ClientHooks",
            serverSide = "com.mahghuuuls.setworked.SideHooks")
    public static SideHooks side;

    private SimpleNetworkWrapper channel;
    private boolean bridgeReady;
    private ServerIntegrations integrations;
    private ModeMessage frozenPolicy;
    private ModeMessage serverPolicy;
    private boolean crystaliteAuthority;
    private final Map<NetHandlerPlayServer, AttributeAvailability> crystaliteViews = new WeakHashMap<>();
    private long crystaliteRevision;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        channel = NetworkRegistry.INSTANCE.newSimpleChannel(Tags.MOD_ID);
        bridgeReady = TooltipMixins.parentSupported() && side.installClientBridge(channel);
        integrations = new ServerIntegrations(event.getSuggestedConfigurationFile());
        channel.registerMessage(ModeMessage.Handler.class, ModeMessage.class, 0, Side.CLIENT);
        channel.registerMessage(CrystaliteAttributeMessage.Handler.class, CrystaliteAttributeMessage.class, 1, Side.CLIENT);
        channel.registerMessage(this::receiveCrystaliteViewer, CrystaliteViewerRequest.class, 2, Side.SERVER);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        integrations.register(bridgeReady);
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        frozenPolicy = integrations.freeze(bridgeReady);
        IntegrationPolicy crystalite = frozenPolicy.policyFor(BetterEndSource.CRYSTALITE);
        crystaliteAuthority = crystalite != null && crystalite.canRemoveOriginal()
                && crystalite.mode() == IntegrationMode.INTEGRATED;
        integrations = null;
    }

    @Mod.EventHandler
    public void serverAboutToStart(FMLServerAboutToStartEvent event) {
        serverPolicy = frozenPolicy;
        IntegrationPolicy scale = frozenPolicy.policyFor(AncientBeastsSource.SCALE);
        if (scale != null && IntegrationPolicy.carriesScaleCooldowns(AncientBeastsSource.SCALE, scale.mode(),
                scale.presentation(), scale.equipmentVerified())) {
            serverPolicy = frozenPolicy.withScaleCooldowns(AncientBeastsSource.cooldowns());
        }
    }

    @SubscribeEvent
    public void playerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            channel.sendTo(serverPolicy, (EntityPlayerMP) event.player);
        }
    }

    private IMessage receiveCrystaliteViewer(CrystaliteViewerRequest request, MessageContext context) {
        if (request.viewerToken() <= 0) {
            return null;
        }
        NetHandlerPlayServer connection = context.getServerHandler();
        connection.player.getServerWorld().addScheduledTask(() -> {
            EntityPlayerMP viewer = connection.player;
            AttributeAvailability previous = crystaliteViews.get(connection);
            if (crystaliteAuthority && viewer.connection == connection
                    && (previous == null || request.viewerToken() > previous.viewerToken)) {
                crystaliteViews.put(connection, new AttributeAvailability(viewer, request.viewerToken()));
            }
        });
        return null;
    }

    @SubscribeEvent
    public void updateCrystaliteAttribute(TickEvent.PlayerTickEvent event) {
        if (!crystaliteAuthority || event.side != Side.SERVER || event.phase != TickEvent.Phase.END
                || !(event.player instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        AttributeAvailability view = crystaliteViews.get(player.connection);
        if (view == null || view.viewer != player || view.world != player.world) {
            return;
        }
        boolean present = player.getAttributeMap().getAttributeInstanceByName(BetterEndSource.BLINDNESS_ATTRIBUTE) != null;
        if (!view.sent || view.present != present) {
            view.sent = true;
            view.present = present;
            channel.sendTo(new CrystaliteAttributeMessage(player.getEntityId(), player.dimension,
                    view.viewerToken, ++crystaliteRevision, present), player);
        }
    }

    @SubscribeEvent
    public void forgetCrystaliteAttribute(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            crystaliteViews.remove(((EntityPlayerMP) event.player).connection);
        }
    }

    @NetworkCheckHandler
    public boolean acceptsRemote(Map<String, String> remote, Side remoteSide) {
        if (!Tags.VERSION.equals(remote.get(Tags.MOD_ID)) || !remote.containsKey("setworks")) {
            return false;
        }
        return remoteSide != Side.SERVER || bridgeReady;
    }

    private static final class AttributeAvailability {
        private final EntityPlayerMP viewer;
        private final World world;
        private final long viewerToken;
        private boolean sent;
        private boolean present;

        private AttributeAvailability(EntityPlayerMP viewer, long viewerToken) {
            this.viewer = viewer;
            this.world = viewer.world;
            this.viewerToken = viewerToken;
        }
    }
}
