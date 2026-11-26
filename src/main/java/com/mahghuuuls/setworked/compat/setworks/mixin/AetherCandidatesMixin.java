package com.mahghuuuls.setworked.compat.setworks.mixin;

import com.mahghuuuls.setworked.compat.setworks.ParentEvaluation;
import com.mahghuuuls.setworks.core.eval.EvaluationInput;
import com.mahghuuuls.setworks.core.eval.Evaluator;
import com.mahghuuuls.setworks.core.eval.PlayerSetState;
import com.mahghuuuls.setworks.core.match.CompiledSet;
import com.mahghuuuls.setworks.core.match.SlotCandidate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;
import java.util.Map;

@Mixin(value = Evaluator.class, remap = false)
public abstract class AetherCandidatesMixin {
    @Redirect(method = "evaluate", at = @At(value = "INVOKE",
            target = "Lcom/mahghuuuls/setworks/core/match/PieceAssignment;assign(Lcom/mahghuuuls/setworks/core/match/CompiledSet;Ljava/util/List;)Ljava/util/Map;"),
            require = 0)
    private Map<String, SlotCandidate> setworked$assignAetherCandidates(CompiledSet set, List<SlotCandidate> slots,
                                                                      PlayerSetState previous, EvaluationInput input) {
        return ParentEvaluation.assign(set, slots, input);
    }
}
