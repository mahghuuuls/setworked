package com.mahghuuuls.setworked.mixin.client;

import com.mahghuuuls.setworked.client.TooltipCoordinator;
import com.mahghuuuls.setworks.client.TooltipHandler;
import com.mahghuuuls.setworks.client.TooltipRenderer;
import com.mahghuuuls.setworks.network.DisplaySnapshot;
import com.mahghuuuls.setworks.network.DisplayState;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(value = TooltipHandler.class, remap = false)
public abstract class SetworksTooltipMixin {
    @Redirect(
            method = "onTooltip(Lnet/minecraftforge/event/entity/player/ItemTooltipEvent;)V",
            at = @At(value = "INVOKE", target = "Lcom/mahghuuuls/setworks/client/TooltipRenderer;"
                    + "render(Lcom/mahghuuuls/setworks/network/DisplaySnapshot;"
                    + "Lcom/mahghuuuls/setworks/network/DisplayState;Ljava/util/List;Z"
                    + "Lcom/mahghuuuls/setworks/client/TooltipRenderer$Translator;)Ljava/util/List;"),
            require = 0
    )
    private List<String> setworked$splitTooltip(DisplaySnapshot snapshot, DisplayState state, List<String> setIds,
                                              boolean shift, TooltipRenderer.Translator translator,
                                              ItemTooltipEvent event) {
        return TooltipCoordinator.INSTANCE.renderUnmanaged(snapshot, state, setIds, shift, translator, event);
    }
}
