package com.mahghuuuls.setworked.mixin.client;

import net.minecraft.util.text.TextFormatting;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WizardryTooltipMixinTest {
    @Test
    void requiresEachQualifiedContributionEvenIfOtherLinesReachItsAppendSite() throws ReflectiveOperationException {
        Method matches = WizardryTooltipMixin.class.getDeclaredMethod(
                "setworked$matchesSourceLine", Object.class, String.class);
        assertTrue(Modifier.isPrivate(matches.getModifiers()), "Mixin's static helper must be private");
        matches.setAccessible(true);
        String heading = "Full set:";
        String cost = "-20% Other element cost";
        assertTrue((boolean) matches.invoke(null, TextFormatting.AQUA + heading, heading));
        assertTrue((boolean) matches.invoke(null, TextFormatting.AQUA + cost, cost));
        assertFalse((boolean) matches.invoke(null, TextFormatting.BLUE + "Extra enchantability", heading));
        assertFalse((boolean) matches.invoke(null, TextFormatting.AQUA + heading, cost));
        assertFalse((boolean) matches.invoke(null, TextFormatting.AQUA + cost, heading));
    }
}
