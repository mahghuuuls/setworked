package com.mahghuuuls.setworked.compat.setworks.mixin;

import com.mahghuuuls.setworked.compat.setworks.ParentEvaluation;
import com.mahghuuuls.setworks.core.eval.PlayerSetState;
import com.mahghuuuls.setworks.core.eval.PlayerStateTracker;
import com.mahghuuuls.setworks.core.location.LocationView;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;
import java.util.UUID;

@Mixin(value = PlayerStateTracker.class, remap = false)
public abstract class ParentTrackerMixin {
    @Shadow
    public abstract PlayerSetState stateOf(UUID player);

    @Redirect(method = {"onPlayerTick", "rebuildEvaluate"}, at = @At(value = "INVOKE",
            target = "Lcom/mahghuuuls/setworks/core/location/LocationView;scan(Lnet/minecraft/entity/player/EntityPlayer;)Ljava/util/Set;"),
            require = 0)
    private Set<String> setworked$scan(LocationView view, EntityPlayer player) {
        return ParentEvaluation.scan(view, player, stateOf(player.getUniqueID()));
    }

    @Inject(method = "onPlayerTick", at = @At("RETURN"), require = 0)
    private void setworked$finishTick(TickEvent.PlayerTickEvent event, CallbackInfo info) {
        ParentEvaluation.clearScan();
    }

    @Inject(method = "rebuildEvaluate", at = @At("RETURN"), require = 0)
    private void setworked$finishRebuild(CallbackInfo info) {
        ParentEvaluation.clearScan();
    }
}
