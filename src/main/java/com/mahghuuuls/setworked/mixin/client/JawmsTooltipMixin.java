package com.mahghuuuls.setworked.mixin.client;

import com.mahghuuuls.setworked.client.SourceCapture;
import com.mahghuuuls.setworked.integration.wizardry.JawmsSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Pseudo
@Mixin(targets = JawmsSource.TOOLTIP_HANDLER, remap = false)
public abstract class JawmsTooltipMixin {
    @Inject(method = "insertAfter(Ljava/util/List;Ljava/lang/String;Ljava/lang/String;)V",
            at = @At("RETURN"), require = 0)
    private static void setworked$observeInsertion(List<String> tooltip, String heading, String replacement,
                                                   CallbackInfo callback) {
        SourceCapture.recordJawmsInsertion(tooltip, heading, replacement);
    }
}
