package com.mahghuuuls.setworked.compat.setworks;

import com.google.common.hash.HashCode;
import com.mahghuuuls.setworked.integration.IntegrationCatalog;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.aether.AetherSource;
import com.mahghuuuls.setworks.api.DefinitionSource;
import com.mahghuuuls.setworks.api.PieceBuilder;
import com.mahghuuuls.setworks.api.SetBuilder;
import com.mahghuuuls.setworks.api.definition.SetDefinition;
import com.mahghuuuls.setworks.core.match.CompiledSet;
import com.mahghuuuls.setworks.core.match.ItemView;
import com.mahghuuuls.setworks.core.match.PieceAssignment;
import com.mahghuuuls.setworks.core.match.SlotCandidate;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AetherEquipmentTest {
    private static final IntegrationSet GRAVITITE = AetherSource.GRAVITITE;
    private static final String CORRECT = "aether_legacy:gravitite_gloves";
    private static final String WRONG = "aether_legacy:zanite_gloves";

    @Test
    void builtInContractKeepsBothMirrorIdsAndOnlyOneActualGloveLocation() {
        SetDefinition nativeSet = SetworksBridge.equipment(GRAVITITE, AetherSource.NATIVE_LOCATION);
        SetDefinition bridgeSet = SetworksBridge.equipment(GRAVITITE, AetherSource.RING_LOCATION);
        assertEquals(nativeSet.id(), bridgeSet.id());
        assertEquals(5, nativeSet.pieces().size());
        assertEquals(5, bridgeSet.pieces().size());
        assertEquals(Collections.singletonList(AetherSource.NATIVE_LOCATION),
                nativeSet.piece("glove").locations());
        assertEquals(Collections.singletonList(AetherSource.RING_LOCATION),
                bridgeSet.piece("glove").locations());
        assertTrue(SetworksBridge.matchesEquipment(GRAVITITE, bridgeSet, DefinitionSource.mod("setworked"),
                AetherSource.RING_LOCATION));
        assertFalse(SetworksBridge.matchesEquipment(GRAVITITE, bridgeSet, DefinitionSource.mod("packfixture"),
                AetherSource.RING_LOCATION));
        assertFalse(SetworksBridge.matchesEquipment(GRAVITITE, nativeSet, DefinitionSource.mod("setworked"),
                AetherSource.RING_LOCATION));
        assertSame(GRAVITITE, IntegrationCatalog.forBonus("setworked:aether_legacy_gravitite_jump"));
        assertSame(GRAVITITE, IntegrationCatalog.forBonus("setworked:aether_legacy_gravitite_fall_immunity"));
    }

    @Test
    void remainingAetherSetsBindExactGearAndLocalizedMirrorIds() throws IOException {
        Properties english = new Properties();
        try (InputStream translations = getClass().getResourceAsStream("/assets/setworked/lang/en_us.lang")) {
            english.load(translations);
        }

        assertArmorContract(english, "neptune", "liquid_movement");
        assertArmorContract(english, "phoenix", "fire_immunity", "liquid_movement");
        assertArmorContract(english, "obsidian", "damage_reduction");
        assertArmorContract(english, "valkyrie", "flight", "fall_immunity");
    }

    private static void assertArmorContract(Properties english, String family, String... effects) {
        String id = "setworked:aether_legacy_" + family;
        IntegrationSet set = IntegrationCatalog.forSet(id);
        assertEquals(AetherSource.MOD_ID, set.source());
        assertTrue(set.additiveHover());
        assertTrue(english.containsKey(set.titleKey()));
        assertEquals(effects.length, set.mirrors().size());
        for (String effect : effects) {
            String bonusId = id + "_" + effect;
            assertSame(set, IntegrationCatalog.forBonus(bonusId));
            assertTrue(english.containsKey(set.mirrors().get(bonusId)));
        }

        for (String part : Arrays.asList("helmet", "chestplate", "leggings", "boots", "gloves")) {
            assertSame(set, IntegrationCatalog.forItem(new ResourceLocation(AetherSource.MOD_ID, family + "_" + part)));
        }
        for (String location : Arrays.asList(AetherSource.NATIVE_LOCATION, AetherSource.RING_LOCATION)) {
            SetDefinition definition = SetworksBridge.equipment(set, location);
            assertEquals(id, definition.id().toString());
            assertEquals(5, definition.pieces().size());
            assertEquals(Collections.singletonList(location), definition.piece("glove").locations());
            assertTrue(SetworksBridge.matchesEquipment(set, definition, DefinitionSource.mod("setworked"), location));
        }
    }

    @Test
    void actualParentMatcherUsesSourceSelectionWithoutChangingOrdinaryRingCandidates() {
        CompiledSet gravitite = new CompiledSet(SetworksBridge.equipment(GRAVITITE, AetherSource.RING_LOCATION));
        SlotCandidate leftWrong = ring("baubles:1", WRONG);
        SlotCandidate rightCorrect = ring("baubles:2", CORRECT);
        SlotCandidate leftCorrect = ring("baubles:1", CORRECT);
        SlotCandidate rightWrong = ring("baubles:2", WRONG);
        List<SlotCandidate> mixed = Arrays.asList(leftWrong, rightCorrect);
        List<SlotCandidate> duplicate = Arrays.asList(leftCorrect, rightCorrect);
        assertSame(rightCorrect, PieceAssignment.assign(gravitite, mixed).get("glove"));
        assertFalse(ParentEvaluation.assignSelectedRing(gravitite, mixed, leftWrong.slotKey()).containsKey("glove"));
        assertSame(leftCorrect, ParentEvaluation.assignSelectedRing(gravitite, Arrays.asList(leftCorrect, rightWrong),
                leftCorrect.slotKey()).get("glove"));
        assertSame(rightCorrect, ParentEvaluation.assignSelectedRing(gravitite, Collections.singletonList(rightCorrect),
                rightCorrect.slotKey()).get("glove"));
        assertFalse(ParentEvaluation.assignSelectedRing(gravitite, duplicate, null).containsKey("glove"));
        assertEquals(1, ParentEvaluation.assignSelectedRing(gravitite, duplicate, leftCorrect.slotKey()).size());

        CompiledSet authored = new CompiledSet(SetBuilder.set("fixture:two_gloves")
                .piece(PieceBuilder.piece("one").at(AetherSource.RING_LOCATION).accept(CORRECT))
                .piece(PieceBuilder.piece("two").at(AetherSource.RING_LOCATION).accept(CORRECT)).build());
        assertEquals(2, ParentEvaluation.assign(authored, duplicate, null).size());
    }

    @Test
    void bridgeAdmissionRequiresTheAdditionalInstalledRoleOnlyForAether() {
        HashCode pinned = HashCode.fromString("3e146a8237a6e8bd2224aef666ce012db87467f7d201d291519fb18bf1e1d6a2");
        assertTrue(SetworksBridge.supportsJewelsEvaluation(pinned, Scan.class, Common.class));
        assertTrue(SetworksBridge.supportsAetherEvaluation(pinned, Scan.class, Common.class, false));
        assertFalse(SetworksBridge.supportsAetherEvaluation(pinned, Scan.class, Common.class, true));
        assertTrue(SetworksBridge.supportsAetherEvaluation(pinned, Scan.class, WithFilter.class, true));
        assertFalse(SetworksBridge.supportsAetherEvaluation(pinned, Object.class, WithFilter.class, true));
    }

    private static SlotCandidate ring(String key, String id) {
        return new SlotCandidate(AetherSource.RING_LOCATION, key, new ItemView() {
            @Override public String registryName() { return id; }
            @Override public int metadata() { return 0; }
            @Override public NBTTagCompound nbt() { return null; }
            @Override public Set<String> oreNames() { return Collections.emptySet(); }
            @Override public boolean isEmpty() { return false; }
        });
    }

    private static final class Scan implements ParentEvaluation.ScanHookInstalled {}
    private static class Common implements ParentEvaluation.EvaluationHookInstalled {}
    private static final class WithFilter extends Common implements ParentEvaluation.AetherCandidateHookInstalled {}
}
