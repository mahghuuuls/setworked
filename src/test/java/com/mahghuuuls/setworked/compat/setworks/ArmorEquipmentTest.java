package com.mahghuuuls.setworked.compat.setworks;

import com.mahghuuuls.setworked.integration.IntegrationCatalog;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworks.api.definition.BonusDefinition;
import com.mahghuuuls.setworks.api.definition.SetDefinition;
import com.mahghuuuls.setworks.api.definition.SetRequirement;
import com.mahghuuuls.setworks.core.match.CompiledSet;
import com.mahghuuuls.setworks.core.match.ItemView;
import com.mahghuuuls.setworks.core.match.PieceAssignment;
import com.mahghuuuls.setworks.core.match.SlotCandidate;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArmorEquipmentTest {
    @ParameterizedTest
    @CsvSource({
            "setworked:mocreatures_scorpion_earth,dirt,setworked:mocreatures_scorpion_earth_speed,1",
            "setworked:mocreatures_scorpion_frost,frost,setworked:mocreatures_scorpion_frost_resistance,2",
            "setworked:mocreatures_scorpion_fire,nether,setworked:mocreatures_scorpion_fire_resistance,3",
            "setworked:mocreatures_scorpion_dark,cave,setworked:mocreatures_scorpion_dark_night_vision,4",
            "setworked:mocreatures_scorpion_undead,undead,setworked:mocreatures_scorpion_undead_strength,5"
    })
    void matchesOnlyNativeItemsInTheirArmorSlots(String setId, String suffix, String bonusId, int tooltipNumber) {
        IntegrationSet set = IntegrationCatalog.forSet(setId);
        assertNotNull(set);
        assertEquals(bonusId, set.bonusId());
        assertEquals("info.mocreatures.setbonusscorp" + tooltipNumber, set.descriptionKey());
        assertSame(set, IntegrationCatalog.forBonus(bonusId));

        SetDefinition equipment = SetworksBridge.equipment(set);
        BonusDefinition bonus = SetworksBridge.mirrorBonus(set);
        assertEquals(setId, equipment.id());
        assertEquals(bonusId, bonus.id());
        assertEquals(1, bonus.requirements().size());
        SetRequirement requirement = bonus.requirementFor(setId);
        assertNotNull(requirement);
        assertTrue(requirement.isAllPieces());
        assertEquals(4, requirement.effectiveThreshold(equipment));

        SlotCandidate head = item("head", "scorphelmet" + suffix);
        SlotCandidate chest = item("chest", "scorpplate" + suffix);
        SlotCandidate legs = item("legs", "scorplegs" + suffix);
        SlotCandidate feet = item("feet", "scorpboots" + suffix);
        for (SlotCandidate piece : Arrays.asList(head, chest, legs, feet)) {
            assertSame(set, IntegrationCatalog.forItem(new ResourceLocation(piece.item().registryName())));
        }

        CompiledSet compiled = new CompiledSet(equipment);
        Map<String, SlotCandidate> full = PieceAssignment.assign(compiled, Arrays.asList(head, chest, legs, feet));
        assertEquals(4, full.size());
        assertEquals(head, full.get("head"));
        assertEquals(chest, full.get("chest"));
        assertEquals(legs, full.get("legs"));
        assertEquals(feet, full.get("feet"));

        String otherBoots = "dirt".equals(suffix) ? "scorpbootsfrost" : "scorpbootsdirt";
        assertMissingFeet(PieceAssignment.assign(compiled, Arrays.asList(head, chest, legs)));
        assertMissingFeet(PieceAssignment.assign(compiled, Arrays.asList(head, chest, legs, item("feet", otherBoots))));
        assertMissingFeet(PieceAssignment.assign(compiled, Arrays.asList(head, chest, legs,
                item("mainhand", "scorpboots" + suffix))));
    }

    private static void assertMissingFeet(Map<String, SlotCandidate> assignment) {
        assertEquals(3, assignment.size());
        assertFalse(assignment.containsKey("feet"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"neutral", "fire", "ice", "lightning", "necromancy", "earth", "sorcery", "healing"})
    void eachSageVariantUsesOnlyItsFourNativeRegistrations(String variant) {
        assertWizardryEquipment(variant, "sage", "hat", "_nonmatching_spells", "warlock");
    }

    @ParameterizedTest
    @ValueSource(strings = {"neutral", "fire", "ice", "lightning", "necromancy", "earth", "sorcery", "healing"})
    void eachWarlockVariantUsesOnlyItsFourNativeRegistrations(String variant) {
        assertWizardryEquipment(variant, "warlock", "hood", "_full_set", "sage");
    }

    private static void assertWizardryEquipment(String variant, String armorClass, String head, String bonusSuffix,
                                                String otherClass) {
        String suffix = "neutral".equals(variant) ? "" : "_" + variant;
        String id = "setworked:ebwizardry_" + armorClass + "_" + variant;
        IntegrationSet set = IntegrationCatalog.forSet(id);
        assertNotNull(set);
        SetDefinition equipment = SetworksBridge.equipment(set);
        BonusDefinition mirror = SetworksBridge.mirrorBonus(set);
        assertEquals(id + bonusSuffix, mirror.id());
        assertSame(set, IntegrationCatalog.forBonus(mirror.id()));
        assertEquals(4, mirror.requirementFor(id).effectiveThreshold(equipment));
        assertTrue(mirror.effects().isEmpty());
        assertEquals(1, mirror.conditions().size());

        String prefix = "ebwizardry:" + armorClass + "_";
        SlotCandidate helmet = item("head", prefix + head + suffix);
        SlotCandidate robe = item("chest", prefix + "robe" + suffix);
        SlotCandidate leggings = item("legs", prefix + "leggings" + suffix);
        SlotCandidate boots = item("feet", prefix + "boots" + suffix);
        for (SlotCandidate piece : Arrays.asList(helmet, robe, leggings, boots)) {
            assertSame(set, IntegrationCatalog.forItem(new ResourceLocation(piece.item().registryName())));
        }
        CompiledSet compiled = new CompiledSet(equipment);
        assertEquals(4, PieceAssignment.assign(compiled, Arrays.asList(helmet, robe, leggings, boots)).size());
        assertMissingFeet(PieceAssignment.assign(compiled, Arrays.asList(helmet, robe, leggings)));
        String otherSuffix = "neutral".equals(variant) ? "_fire" : "";
        assertMissingFeet(PieceAssignment.assign(compiled, Arrays.asList(helmet, robe, leggings,
                item("feet", prefix + "boots" + otherSuffix))));
        assertMissingFeet(PieceAssignment.assign(compiled, Arrays.asList(helmet, robe, leggings,
                item("feet", "ebwizardry:" + otherClass + "_boots" + suffix))));
        assertMissingFeet(PieceAssignment.assign(compiled, Arrays.asList(helmet, robe, leggings,
                item("mainhand", prefix + "boots" + suffix))));
    }

    private static SlotCandidate item(String slot, String id) {
        return new SlotCandidate(slot, slot, new ItemView() {
            @Override
            public String registryName() {
                return id.indexOf(':') >= 0 ? id : "mocreatures:" + id;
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
