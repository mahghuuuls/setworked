package com.mahghuuuls.setworked.mixin.client;

import com.mahghuuuls.setworked.client.ClientHooks;
import com.mahghuuuls.setworks.network.SetworksNetwork.SnapshotMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SnapshotMessage.Handler.class, remap = false)
public abstract class ParentSnapshotMixin {
    @Inject(method = "onMessage(Lcom/mahghuuuls/setworks/network/SetworksNetwork$SnapshotMessage;Lnet/minecraftforge/fml/common/network/simpleimpl/MessageContext;)Lnet/minecraftforge/fml/common/network/simpleimpl/IMessage;",
            at = @At("HEAD"), require = 0)
    private void setworked$observeSnapshot(SnapshotMessage message, MessageContext context, CallbackInfoReturnable<IMessage> info) {
        ClientHooks.observeParentSnapshot(context.getClientHandler(), message.snapshot());
    }
}
