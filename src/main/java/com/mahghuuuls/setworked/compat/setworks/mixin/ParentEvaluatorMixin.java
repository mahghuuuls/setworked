package com.mahghuuuls.setworked.compat.setworks.mixin;

import com.mahghuuuls.setworked.compat.setworks.ParentEvaluation;
import com.mahghuuuls.setworks.core.eval.EvaluationInput;
import com.mahghuuuls.setworks.core.eval.Evaluator;
import com.mahghuuuls.setworks.core.eval.PlayerSetState;
import com.mahghuuuls.setworks.core.match.CompiledDefinitions;
import com.mahghuuuls.setworks.core.match.CompiledSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collection;
import java.util.List;

@Mixin(value = Evaluator.class, remap = false)
public abstract class ParentEvaluatorMixin {
    @Redirect(method = "evaluate", at = @At(value = "INVOKE",
            target = "Lcom/mahghuuuls/setworks/core/match/CompiledDefinitions;sets()Ljava/util/Collection;"), require = 0)
    private Collection<CompiledSet> setworked$availableSets(CompiledDefinitions definitions,
                                                            PlayerSetState previous, EvaluationInput input) {
        return ParentEvaluation.setsFor(definitions, input);
    }

    @Redirect(method = "evaluate", at = @At(value = "INVOKE",
            target = "Lcom/mahghuuuls/setworks/core/match/CompiledDefinitions;setsReferencing(Ljava/lang/String;)Ljava/util/List;"),
            require = 0)
    private List<String> setworked$changedSets(CompiledDefinitions definitions, String location,
                                               PlayerSetState previous, EvaluationInput input) {
        return ParentEvaluation.changedSets(definitions, location, input);
    }
}
