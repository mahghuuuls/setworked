package com.mahghuuuls.setworked.client.wizardry;

import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.wizardry.WizardrySource;
import net.minecraft.client.resources.I18n;

import java.math.BigDecimal;

/** Localizes the signed additive potency provided by the current host. */
public final class WarlockDescription {
    private WarlockDescription() {
    }

    public static String format(IntegrationSet set, float potency) {
        String percentagePoints = new BigDecimal(Float.toString(potency)).movePointRight(2)
                .stripTrailingZeros().toPlainString();
        String key = set == WizardrySource.WARLOCK_NEUTRAL
                ? "setworked.ebwizardry_warlock.potency_neutral" : "setworked.ebwizardry_warlock.potency";
        return I18n.format(key, potency > 0 ? "+" + percentagePoints : percentagePoints);
    }
}
