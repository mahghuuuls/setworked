package com.mahghuuuls.setworked.compat.setworks;

import com.mahghuuuls.setworked.integration.mocreatures.ScorpionSet;
import com.mahghuuuls.setworks.api.definition.SetDefinition;
import com.mahghuuuls.setworks.core.match.CompiledSet;
import com.mahghuuuls.setworks.core.match.ItemView;
import com.mahghuuuls.setworks.core.match.PieceAssignment;
import com.mahghuuuls.setworks.core.match.SlotCandidate;
import net.minecraft.nbt.NBTTagCompound;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class EarthEquipmentTest {
    private static final SlotCandidate HEAD = item("head", "mocreatures:scorphelmetdirt");
    private static final SlotCandidate CHEST = item("chest", "mocreatures:scorpplatedirt");
    private static final SlotCandidate LEGS = item("legs", "mocreatures:scorplegsdirt");
    private static final SlotCandidate FEET = item("feet", "mocreatures:scorpbootsdirt");

    private static CompiledSet earth;

    @BeforeAll
    static void loadRegistrationDefinition() throws ReflectiveOperationException {
        // Inspect the exact production definition without installing a global Setworks registrar in the test JVM.
        Method equipment = SetworksBridge.class.getDeclaredMethod("equipment", ScorpionSet.class);
        equipment.setAccessible(true);
        earth = new CompiledSet((SetDefinition) equipment.invoke(null, ScorpionSet.EARTH));
    }

    @Test
    void matchesOnlyTheFourEarthItemsInTheirArmorSlots() {
        Map<String, SlotCandidate> full = PieceAssignment.assign(earth, Arrays.asList(HEAD, CHEST, LEGS, FEET));
        assertEquals(4, full.size());
        assertEquals(HEAD, full.get("head"));
        assertEquals(CHEST, full.get("chest"));
        assertEquals(LEGS, full.get("legs"));
        assertEquals(FEET, full.get("feet"));

        assertMissingFeet(PieceAssignment.assign(earth, Arrays.asList(HEAD, CHEST, LEGS)));
        assertMissingFeet(PieceAssignment.assign(earth,
                Arrays.asList(HEAD, CHEST, LEGS, item("feet", "mocreatures:scorpbootsfrost"))));
        assertMissingFeet(PieceAssignment.assign(earth,
                Arrays.asList(HEAD, CHEST, LEGS, item("mainhand", "mocreatures:scorpbootsdirt"))));
    }

    private static void assertMissingFeet(Map<String, SlotCandidate> assignment) {
        assertEquals(3, assignment.size());
        assertFalse(assignment.containsKey("feet"));
    }

    private static SlotCandidate item(String slot, String id) {
        return new SlotCandidate(slot, slot, new ItemView() {
            @Override
            public String registryName() {
                return id;
            }

            @Override
            public int metadata() {
                return 0;
            }

            @Override
            public NBTTagCompound nbt() {
                return null;
            }

            @Override
            public Set<String> oreNames() {
                return Collections.emptySet();
            }

            @Override
            public boolean isEmpty() {
                return false;
            }
        });
    }
}
