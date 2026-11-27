package com.mahghuuuls.setworked;

import com.mahghuuuls.setworked.integration.ServerIntegrations;
import com.mahghuuuls.setworked.mixin.TooltipMixins;
import com.mahghuuuls.setworked.network.ModeMessage;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.network.NetworkCheckHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Map;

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
    private ModeMessage policy = new ModeMessage();

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        bridgeReady = TooltipMixins.parentSupported() && side.installClientBridge();
        integrations = new ServerIntegrations(event.getSuggestedConfigurationFile());
        channel = NetworkRegistry.INSTANCE.newSimpleChannel(Tags.MOD_ID);
        channel.registerMessage(ModeMessage.Handler.class, ModeMessage.class, 0, Side.CLIENT);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        integrations.register(bridgeReady);
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        policy = integrations.freeze(bridgeReady);
        integrations = null;
    }

    @SubscribeEvent
    public void playerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            channel.sendTo(policy, (EntityPlayerMP) event.player);
        }
    }

    @NetworkCheckHandler
    public boolean acceptsRemote(Map<String, String> remote, Side remoteSide) {
        if (!Tags.VERSION.equals(remote.get(Tags.MOD_ID)) || !remote.containsKey("setworks")) {
            return false;
        }
        return remoteSide != Side.SERVER || bridgeReady;
    }
}
