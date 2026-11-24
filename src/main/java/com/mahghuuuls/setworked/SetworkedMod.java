package com.mahghuuuls.setworked;

import com.mahghuuuls.setworked.compat.setworks.SetworksBridge;
import com.mahghuuuls.setworked.integration.SkipLog;
import com.mahghuuuls.setworked.integration.mocreatures.MoCreaturesSource;
import com.mahghuuuls.setworked.integration.mocreatures.ScorpionSet;
import com.mahghuuuls.setworked.mixin.TooltipMixins;
import com.mahghuuuls.setworked.network.ModeMessage;
import com.mahghuuuls.setworks.api.RegistrationResult;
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
        dependencies = "required-after:setworks@[1.1.0,);required-after:mixinbooter@[12.1,);after:mocreatures",
        useMetadata = false
)
public final class SetworkedMod {
    @SidedProxy(clientSide = "com.mahghuuuls.setworked.client.ClientHooks",
            serverSide = "com.mahghuuuls.setworked.SideHooks")
    public static SideHooks side;

    private final SkipLog diagnostics = new SkipLog();
    private SimpleNetworkWrapper channel;
    private boolean bridgeReady;
    private boolean sourceReady;
    private boolean registered;
    private ModeMessage policy = new ModeMessage();

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        bridgeReady = TooltipMixins.parentSupported() && side.installClientBridge();
        channel = NetworkRegistry.INSTANCE.newSimpleChannel(Tags.MOD_ID);
        channel.registerMessage(ModeMessage.Handler.class, ModeMessage.class, 0, Side.CLIENT);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        ScorpionSet set = ScorpionSet.EARTH;
        MoCreaturesSource.Readiness source = MoCreaturesSource.readiness(set);
        if (source == MoCreaturesSource.Readiness.ABSENT) {
            return;
        }
        if (source != MoCreaturesSource.Readiness.READY) {
            diagnostics.skip(set, sourceReason(source));
            return;
        }
        sourceReady = true;
        if (!bridgeReady) {
            diagnostics.skip(set, "the Setworks tooltip bridge could not be verified");
            return;
        }
        RegistrationResult result = SetworksBridge.register(set);
        registered = result.isOk();
        if (!registered) {
            diagnostics.skip(set, "Setworks registration failed: " + result.message());
        }
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        ScorpionSet set = ScorpionSet.EARTH;
        boolean eligible = registered && SetworksBridge.eligible(set);
        if (registered && !eligible) {
            diagnostics.skip(set, "the final Setworks definition changed the original equipment requirements");
        }
        policy = new ModeMessage(sourceReady && bridgeReady, eligible,
                bridgeReady && SetworksBridge.isAuthoredReplacement(set));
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

    private static String sourceReason(MoCreaturesSource.Readiness source) {
        switch (source) {
            case UNSUPPORTED:
                return "this Mo' Creatures version has no verified integration";
            case ITEMS_UNAVAILABLE:
                return "the expected armor items or slots could not be verified";
            case EFFECT_DISABLED:
                return "Mo' Creatures ArmorSetEffects is off";
            default:
                return "Mo' Creatures ArmorSetEffects could not be read";
        }
    }
}
