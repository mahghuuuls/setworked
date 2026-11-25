package com.mahghuuuls.setworked.mixin.client;

import com.mahghuuuls.setworked.client.ClientHooks;
import com.mahghuuuls.setworked.integration.wizardry.JawmsSource;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = JawmsSource.RULES_HANDLER, remap = false)
public abstract class JawmsRulesMixin {
    @Inject(method = "onMessage(Lnet/minecraftforge/fml/common/network/simpleimpl/IMessage;"
            + "Lnet/minecraftforge/fml/common/network/simpleimpl/MessageContext;)"
            + "Lnet/minecraftforge/fml/common/network/simpleimpl/IMessage;", at = @At("HEAD"), require = 0)
    private void setworked$observeCurrentRules(IMessage message, MessageContext context,
                                              CallbackInfoReturnable<IMessage> callback) {
        ClientHooks.receiveJawmsRules(context.netHandler, message);
    }
}
