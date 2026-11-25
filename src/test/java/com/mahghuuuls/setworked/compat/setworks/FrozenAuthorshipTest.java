package com.mahghuuuls.setworked.compat.setworks;

import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.wizardry.WizardrySource;
import com.mahghuuuls.setworks.SetworksMod;
import com.mahghuuuls.setworks.SetworksRuntime;
import com.mahghuuuls.setworks.api.BonusBuilder;
import com.mahghuuuls.setworks.api.BonusModification;
import com.mahghuuuls.setworks.api.DefinitionSource;
import com.mahghuuuls.setworks.api.definition.ConditionSpec;
import com.mahghuuuls.setworks.api.definition.EffectSpec;
import com.mahghuuuls.setworks.core.definition.DefinitionRegistry;
import com.mahghuuuls.setworks.core.definition.ValidationContext;
import com.mahghuuuls.setworks.core.definition.ValidationReport;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FrozenAuthorshipTest {
    private static final IntegrationSet SAGE = WizardrySource.SAGE_NEUTRAL;
    private static final DefinitionSource MOD = DefinitionSource.mod("setworked");
    private static final DefinitionSource SCRIPT = DefinitionSource.script("sage-fixture.zs", "");

    @Test
    void distinguishesDescriptionEditsFromSameIdAuthoredReplacementsAfterFreeze() throws ReflectiveOperationException {
        Field runtimeField = SetworksMod.class.getDeclaredField("runtime");
        runtimeField.setAccessible(true);
        Object previous = runtimeField.get(null);
        try {
            SetworksRuntime edited = withBuiltInMirror();
            assertTrue(edited.registry().modifyBonus(SAGE.bonusId(),
                    BonusModification.modify().description("Edited Sage mana description"), SCRIPT).isOk());
            finish(edited, runtimeField, "Edited Sage mana description");
            assertFalse(SetworksBridge.isAuthoredReplacement(SAGE));

            SetworksRuntime replaced = withBuiltInMirror();
            assertTrue(replaced.registry().registerBonus(BonusBuilder.bonus(SAGE.bonusId())
                    .requiresAll(SAGE.setId()).description("Authored same-ID Sage replacement").build(), SCRIPT, true)
                    .isOk());
            finish(replaced, runtimeField, "Authored same-ID Sage replacement");
            assertTrue(SetworksBridge.isAuthoredReplacement(SAGE));
        } finally {
            runtimeField.set(null, previous);
        }
    }

    private static SetworksRuntime withBuiltInMirror() {
        SetworksRuntime runtime = new SetworksRuntime();
        DefinitionRegistry registry = runtime.registry();
        assertTrue(registry.registerSet(SetworksBridge.equipment(SAGE), MOD, false).isOk());
        assertTrue(registry.registerBonus(SetworksBridge.mirrorBonus(SAGE), MOD, false).isOk());
        return runtime;
    }

    private static void finish(SetworksRuntime runtime, Field runtimeField, String expected)
            throws IllegalAccessException {
        ValidationReport report = runtime.registry().freeze(new FixtureRegistries());
        assertFalse(report.hasProblems(), () -> report.lines().toString());
        assertEquals(expected, runtime.registry().definitions().bonus(SAGE.bonusId()).description());
        runtimeField.set(null, runtime);
    }

    private static final class FixtureRegistries implements ValidationContext {
        @Override public boolean itemExists(String id) { return id.startsWith("ebwizardry:sage_"); }
        @Override public boolean locationExists(String id) { return true; }
        @Override public boolean oreHasEntries(String name) { return false; }
        @Override public boolean effectKindExists(String id) { return false; }
        @Override public String effectProblem(EffectSpec effect) { return null; }
        @Override public boolean conditionKindExists(String id) { return false; }
        @Override public String conditionProblem(ConditionSpec condition) { return null; }
        @Override public boolean exactNbtParses(String text) { return false; }
    }
}
