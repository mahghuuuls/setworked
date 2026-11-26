package com.mahghuuuls.setworked.mixin.client;

import com.mahghuuuls.setworked.client.SourceCapture;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.wizardry.WizardrySource;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Pseudo
@Mixin(targets = WizardrySource.ARMOR_CLASS, remap = false)
public abstract class WizardryTooltipMixin {
    @Inject(method = {"func_77624_a", "addInformation"}, at = @At("HEAD"), require = 0)
    private void setworked$startCapture(ItemStack stack, World world, List<String> tooltip, ITooltipFlag flag,
                                      CallbackInfo callback) {
        SourceCapture.begin(stack, tooltip, this, WizardrySource.SOURCE);
    }

    @Redirect(method = {"func_77624_a", "addInformation"},
            at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", ordinal = 3), require = 0)
    private boolean setworked$captureHeading(List<Object> tooltip, Object line) {
        if (SourceCapture.capturedSet(tooltip) != null
                && setworked$matchesSourceLine(line, I18n.format("item.ebwizardry:wizard_armour.full_set"))) {
            return SourceCapture.append(tooltip, line);
        }
        return tooltip.add(line);
    }

    @Redirect(method = {"func_77624_a", "addInformation"},
            at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", ordinal = 4), require = 0)
    private boolean setworked$captureBonus(List<Object> tooltip, Object line) {
        IntegrationSet set = SourceCapture.capturedSet(tooltip);
        if (set != null) {
            String description;
            if (WizardrySource.WARLOCK_SETS.contains(set)) {
                description = I18n.format("item.ebwizardry:warlock_armour.full_set_bonus",
                        WizardrySource.STOCK_WARLOCK_SPEED_PERCENT);
            } else if (WizardrySource.BATTLEMAGE_SETS.contains(set)) {
                description = I18n.format("item.ebwizardry:battlemage_armour.full_set_bonus");
            } else {
                description = I18n.format("item.ebwizardry:sage_armour.full_set_bonus",
                        WizardrySource.STOCK_SAGE_DISCOUNT_PERCENT);
            }
            if (setworked$matchesSourceLine(line, description)) {
                return SourceCapture.append(tooltip, line);
            }
        }
        return tooltip.add(line);
    }

    @Unique
    private static boolean setworked$matchesSourceLine(Object line, String translation) {
        return (TextFormatting.AQUA + translation).equals(line);
    }
}
