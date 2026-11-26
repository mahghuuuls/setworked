package com.mahghuuuls.setworked.mixin.client;

import com.mahghuuuls.setworked.client.ClientHooks;
import com.mahghuuuls.setworks.network.SetworksNetwork.StateMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = StateMessage.Handler.class, remap = false)
public abstract class JewelsStateMixin {
    @Inject(method = "onMessage(Lcom/mahghuuuls/setworks/network/SetworksNetwork$StateMessage;Lnet/minecraftforge/fml/common/network/simpleimpl/MessageContext;)Lnet/minecraftforge/fml/common/network/simpleimpl/IMessage;",
            at = @At("HEAD"), require = 0)
    private void setworked$observeState(StateMessage message, MessageContext context, CallbackInfoReturnable<IMessage> info) {
        ClientHooks.observeJewelsState(context.getClientHandler(), message.state());
    }
}
