package com.mahghuuuls.setworked.compat.setworks;

import com.google.common.hash.HashCode;
import com.mahghuuuls.setworked.compat.setworks.mixin.ParentEvaluatorMixin;
import com.mahghuuuls.setworked.integration.IntegrationCatalog;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.ancientbeasts.AncientBeastsSource;
import com.mahghuuuls.setworked.integration.betterend.BetterEndSource;
import com.mahghuuuls.setworked.integration.dungeonadditions.DungeonAdditionsSource;
import com.mahghuuuls.setworked.integration.shipwrecks.ShipwrecksSource;
import com.mahghuuuls.setworked.integration.stygian.StygianSource;
import com.mahghuuuls.setworked.integration.wizardry.JewelsSource;
import com.mahghuuuls.setworks.api.BonusBuilder;
import com.mahghuuuls.setworks.api.BonusState;
import com.mahghuuuls.setworks.api.ILocation;
import com.mahghuuuls.setworks.api.DefinitionSource;
import com.mahghuuuls.setworks.api.PieceBuilder;
import com.mahghuuuls.setworks.api.SetBuilder;
import com.mahghuuuls.setworks.api.SlotStack;
import com.mahghuuuls.setworks.api.definition.BonusDefinition;
import com.mahghuuuls.setworks.api.definition.ConditionSpec;
import com.mahghuuuls.setworks.api.definition.EffectSpec;
import com.mahghuuuls.setworks.api.definition.PieceDefinition;
import com.mahghuuuls.setworks.api.definition.SetDefinition;
import com.mahghuuuls.setworks.api.definition.SetRequirement;
import com.mahghuuuls.setworks.core.definition.DefinitionRegistry;
import com.mahghuuuls.setworks.core.definition.ValidationContext;
import com.mahghuuuls.setworks.core.definition.ValidationReport;
import com.mahghuuuls.setworks.core.eval.ConditionEvaluator;
import com.mahghuuuls.setworks.core.eval.EvaluationInput;
import com.mahghuuuls.setworks.core.eval.Evaluator;
import com.mahghuuuls.setworks.core.eval.PlayerSetState;
import com.mahghuuuls.setworks.core.location.LocationView;
import com.mahghuuuls.setworks.core.match.CompiledDefinitions;
import com.mahghuuuls.setworks.core.match.CompiledSet;
import com.mahghuuuls.setworks.core.match.ItemView;
import com.mahghuuuls.setworks.core.match.PieceAssignment;
import com.mahghuuuls.setworks.core.match.SlotCandidate;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

class ArmorEquipmentTest {
    @Test
    void lunarRequiresTheExactChestplateAndLeggings() {
        IntegrationSet set = StygianSource.LUNAR;
        assertSame(set, IntegrationCatalog.forItem(new ResourceLocation("stygian:lunar_chestplate")));
        assertSame(set, IntegrationCatalog.forItem(new ResourceLocation("stygian:lunar_leggings")));
        assertNull(IntegrationCatalog.forItem(new ResourceLocation("stygian:lunar_pickaxe")));
        assertEquals("setworked:stygian_lunar_night_resistance", set.bonusId());
        CompiledSet gear = new CompiledSet(SetworksBridge.equipment(set));
        SlotCandidate chest = item("chest", "stygian:lunar_chestplate");
        SlotCandidate legs = item("legs", "stygian:lunar_leggings");
        assertEquals(2, PieceAssignment.assign(gear, Arrays.asList(chest, legs)).size());
        assertEquals(1, PieceAssignment.assign(gear, Arrays.asList(chest,
                item("legs", "minecraft:iron_leggings"))).size());
    }

    @Test
    void divingSuitRecognizesFourExactSlotsAndOneAdditiveMirror() {
        IntegrationSet set = ShipwrecksSource.DIVING_SUIT;
        assertTrue(set.additiveHover());
        assertEquals("setworked:shipwrecks_winslow_diving_suit_water_breathing", set.bonusId());
        assertSame(set, IntegrationCatalog.forItem(new ResourceLocation("shipwrecks_winslow:diving_chest")));
        CompiledSet gear = new CompiledSet(SetworksBridge.equipment(set));
        SlotCandidate helmet = item("head", "shipwrecks_winslow:diving_helmet");
        SlotCandidate chest = item("chest", "shipwrecks_winslow:diving_chest");
        SlotCandidate legs = item("legs", "shipwrecks_winslow:diving_legs");
        SlotCandidate boots = item("feet", "shipwrecks_winslow:diving_boots");
        assertEquals(4, PieceAssignment.assign(gear, Arrays.asList(helmet, chest, legs, boots)).size());
        assertEquals(3, PieceAssignment.assign(gear, Arrays.asList(helmet, chest, legs,
                item("feet", "minecraft:iron_boots"))).size());
    }

    @Test
    void dungeonAdditionsDefinesExactFourPieceAndTwoPieceOutfits() {
        IntegrationSet flame = DungeonAdditionsSource.FLAME;
        IntegrationSet draugr = DungeonAdditionsSource.DRAUGR;
        assertEquals("setworked:da_flame_metal_fire_resistance", flame.bonusId());
        assertEquals("setworked:da_draugr_hurt_strength", draugr.bonusId());
        assertSame(flame, IntegrationCatalog.forItem(new ResourceLocation("da:flame_boots")));
        assertSame(draugr, IntegrationCatalog.forItem(new ResourceLocation("da:draugr_chestplate")));
        CompiledSet flameGear = new CompiledSet(SetworksBridge.equipment(flame));
        CompiledSet draugrGear = new CompiledSet(SetworksBridge.equipment(draugr));
        SlotCandidate helmet = item("head", "da:flame_helmet");
        SlotCandidate chest = item("chest", "da:flame_chestplate");
        SlotCandidate legs = item("legs", "da:flame_leggings");
        SlotCandidate boots = item("feet", "da:flame_boots");
        assertEquals(4, PieceAssignment.assign(flameGear, Arrays.asList(helmet, chest, legs, boots)).size());
        assertEquals(3, PieceAssignment.assign(flameGear, Arrays.asList(helmet, chest, legs)).size());
        assertEquals(2, PieceAssignment.assign(draugrGear, Arrays.asList(item("head", "da:draugr_helmet"),
                item("chest", "da:draugr_chestplate"), legs, boots)).size());
        assertEquals(1, PieceAssignment.assign(draugrGear, Arrays.asList(item("head", "da:draugr_helmet"), chest)).size());
    }

    @Test
    void scaleRequiresTheHoodAndChestplateAndPublishesTwoSeparateMirrors() {
        IntegrationSet scale = AncientBeastsSource.SCALE;
        SetDefinition equipment = SetworksBridge.equipment(scale);
        CompiledSet compiled = new CompiledSet(equipment);
        SlotCandidate hood = item("head", "ancientbeasts:scale_hood");
        SlotCandidate chest = item("chest", "ancientbeasts:scale_armor");
        assertTrue(scale.additiveHover());
        assertEquals(2, equipment.pieces().size());
        assertEquals(2, PieceAssignment.assign(compiled, Arrays.asList(hood, chest)).size());
        assertEquals(1, PieceAssignment.assign(compiled, Arrays.asList(hood, item("chest", "minecraft:iron_chestplate"))).size());
        assertSame(scale, IntegrationCatalog.forBonus("setworked:ancientbeasts_scale_hurt_tornadoes"));
        assertSame(scale, IntegrationCatalog.forBonus("setworked:ancientbeasts_scale_interact_tornadoes"));
        assertEquals(2, scale.mirrors().size());
        assertTrue(SetworksBridge.mirrorBonus(scale).effects().isEmpty());
    }

    @Test
    void crystaliteMatchesOnlyTheFourExactArmorSlotsAndKeepsTheMirrorInert() {
        IntegrationSet set = BetterEndSource.CRYSTALITE;
        SetDefinition equipment = SetworksBridge.equipment(set);
        CompiledSet compiled = new CompiledSet(equipment);
        SlotCandidate helmet = item("head", "betterendforge:crystalite_helmet");
        SlotCandidate chest = item("chest", "betterendforge:crystalite_chestplate");
        SlotCandidate leggings = item("legs", "betterendforge:crystalite_leggings");
        SlotCandidate boots = item("feet", "betterendforge:crystalite_boots");
        assertSame(set, IntegrationCatalog.forItem(new ResourceLocation(leggings.item().registryName())));
        assertTrue(set.additiveHover());
        assertEquals(4, PieceAssignment.assign(compiled, Arrays.asList(helmet, chest, leggings, boots)).size());
        assertEquals(3, PieceAssignment.assign(compiled,
                Arrays.asList(helmet, chest, leggings, item("feet", "minecraft:diamond_boots"))).size());
        BonusDefinition mirror = SetworksBridge.mirrorBonus(set);
        assertEquals("setworked:betterendforge_crystalite_regeneration", mirror.id());
        assertEquals(4, mirror.requirementFor(set.setId()).effectiveThreshold(equipment));
        assertTrue(mirror.effects().isEmpty());
    }

    @Test
    void liveJewelsAvailabilityInvalidatesRawSlotsAndBlocksAnAuthoredRequirement() throws ReflectiveOperationException {
        IntegrationSet jewels = JewelsSource.SET;
        SetDefinition set = SetworksBridge.equipment(jewels);
        DefinitionSource mod = DefinitionSource.mod("setworked");
        DefinitionSource script = DefinitionSource.script("fixture.zs", "");
        assertTrue(SetworksBridge.matchesEquipment(jewels, set, mod));
        assertFalse(SetworksBridge.matchesEquipment(jewels, set, script));
        List<PieceDefinition> changedPieces = new ArrayList<>(set.pieces());
        PieceDefinition ring = changedPieces.get(0);
        changedPieces.set(0, new PieceDefinition(ring.name(), ring.alternatives(), Collections.singletonList("hotbar")));
        assertFalse(SetworksBridge.matchesEquipment(jewels, set.withPieces(changedPieces), mod));

        BonusDefinition authored = BonusBuilder.bonus("fixture:haste").requires(jewels.setId(), 2)
                .description("Fixture authored threshold").build();
        DefinitionRegistry registry = new DefinitionRegistry();
        assertTrue(registry.registerSet(set, mod, false).isOk());
        assertTrue(registry.registerBonus(authored, script, false).isOk());
        SetDefinition beltSet = SetBuilder.set("fixture:independent_belt").piece(PieceBuilder.piece("stick")
                .at(ParentEvaluation.HOOK_BELT).accept("minecraft:stick")).build();
        assertTrue(registry.registerSet(beltSet, script, false).isOk());
        ValidationReport report = registry.freeze(new FixtureRegistries());
        assertFalse(report.hasProblems(), () -> report.lines().toString());
        CompiledDefinitions definitions = new CompiledDefinitions(registry.definitions());
        try (JewelsFixture fixture = new JewelsFixture(definitions)) {
            PlayerSetState empty = PlayerSetState.empty(fixture.player.getUniqueID(), "test");
            Evaluator.Result active = fixture.evaluate(empty, true, null, fixture.beltItem);
            assertEquals(2, active.state().sets().get(jewels.setId()).count());
            assertEquals(1, active.state().sets().get(beltSet.id()).count());
            assertTrue(active.state().isActive(authored.id()));
            assertEquals(1, active.transitions().size());
            assertTrue(active.transitions().get(0).activated());

            Evaluator.Result disabled = fixture.evaluate(active.state(), false, "Ring disabled", fixture.beltItem);
            assertEquals(Collections.singleton(ParentEvaluation.HOOK_BELT), fixture.input.changedLocations());
            assertFalse(disabled.state().sets().containsKey(jewels.setId()));
            assertEquals(BonusState.MISSING_EQUIPMENT, disabled.state().bonuses().get(authored.id()).state());
            assertEquals(jewels.setId() + " 0/2", disabled.state().bonuses().get(authored.id()).detail());
            assertEquals(1, disabled.transitions().size());
            assertTrue(disabled.transitions().get(0).deactivated());
            assertSame(active.state().sets().get(beltSet.id()), disabled.state().sets().get(beltSet.id()));

            Evaluator.Result restored = fixture.evaluate(disabled.state(), false, null, fixture.beltItem);
            assertEquals(Collections.singleton(ParentEvaluation.HOOK_BELT), fixture.input.changedLocations());
            assertEquals(2, restored.state().sets().get(jewels.setId()).count());
            assertTrue(restored.state().isActive(authored.id()));
            assertEquals(1, restored.transitions().size());
            assertTrue(restored.transitions().get(0).activated());
            assertTrue(fixture.input.slots().stream().anyMatch(slot -> "baubles:1".equals(slot.slotKey())));
            assertTrue(fixture.input.slots().stream().anyMatch(slot -> "baubles:2".equals(slot.slotKey())));

            Evaluator.Result unchanged = fixture.evaluate(restored.state(), false, null, fixture.beltItem);
            assertTrue(fixture.input.changedLocations().isEmpty());
            assertTrue(unchanged.transitions().isEmpty());
            Evaluator.Result changed = fixture.evaluate(unchanged.state(), false, "Ring disabled", ItemStack.EMPTY);
            assertEquals(0, changed.state().sets().get(beltSet.id()).count());
            assertFalse(changed.state().sets().containsKey(jewels.setId()));
        }
    }

    // Drive the redirect bodies around the real parent evaluator in an ordinary JUnit JVM.
    private static final class JewelsFixture implements AutoCloseable {
        private final EntityPlayer player;
        private final ItemStack beltItem;
        private final JewelsSource source;
        private final LocationView view;
        private final Evaluator evaluator;
        private final Constructor<JewelsSource.Accessories> observation;
        private PlayerSetState previous;
        private EvaluationInput input;

        JewelsFixture(CompiledDefinitions definitions) throws ReflectiveOperationException {
            Bootstrap.register();
            player = mock(EntityPlayer.class);
            when(player.getUniqueID()).thenReturn(UUID.randomUUID());
            source = mock(JewelsSource.class);
            observation = JewelsSource.Accessories.class.getDeclaredConstructor(ItemStack.class, ItemStack.class, String.class);
            observation.setAccessible(true);
            beltItem = new ItemStack(Items.STICK);
            Item ring = new Item().setRegistryName(JewelsSource.RING);
            List<SlotStack> rings = Arrays.asList(new SlotStack("baubles:1", new ItemStack(ring)),
                    new SlotStack("baubles:2", new ItemStack(ring)));
            ILocation ringLocation = mock(ILocation.class);
            when(ringLocation.id()).thenReturn("baubles:ring");
            when(ringLocation.read(player)).thenReturn(rings);
            ILocation beltLocation = mock(ILocation.class);
            when(beltLocation.id()).thenReturn(ParentEvaluation.HOOK_BELT);
            when(beltLocation.read(player)).thenAnswer(call -> Collections.singletonList(
                    new SlotStack("belt", ParentEvaluation.locations(source, player).hook)));
            view = new LocationView(Arrays.asList(ringLocation, beltLocation));

            ParentEvaluatorMixin redirect = new ParentEvaluatorMixin() {};
            Method sets = ParentEvaluatorMixin.class.getDeclaredMethod("setworked$availableSets", CompiledDefinitions.class,
                    PlayerSetState.class, EvaluationInput.class);
            Method affected = ParentEvaluatorMixin.class.getDeclaredMethod("setworked$changedSets", CompiledDefinitions.class,
                    String.class, PlayerSetState.class, EvaluationInput.class);
            sets.setAccessible(true);
            affected.setAccessible(true);
            CompiledDefinitions intercepted = spy(definitions);
            doAnswer(call -> sets.invoke(redirect, definitions, previous, input)).when(intercepted).sets();
            doAnswer(call -> affected.invoke(redirect, definitions, call.getArgument(0), previous, input))
                    .when(intercepted).setsReferencing(anyString());
            evaluator = new Evaluator(intercepted, ConditionEvaluator.NONE, 20);
            ParentEvaluation.bind(source);
        }

        Evaluator.Result evaluate(PlayerSetState previous, boolean rebuild, String failure, ItemStack belt)
                throws ReflectiveOperationException {
            when(source.readAccessories(player)).thenReturn(observation.newInstance(belt, ItemStack.EMPTY, failure));
            this.previous = previous;
            Set<String> changed = ParentEvaluation.scan(view, player, previous);
            input = new EvaluationInput(view.candidates(), changed, rebuild, 0, false, false, player);
            try {
                return evaluator.evaluate(previous, input);
            } finally {
                ParentEvaluation.clearScan();
            }
        }

        @Override
        public void close() {
            ParentEvaluation.clearScan();
            ParentEvaluation.bind(null);
        }
    }

    @Test
    void bothInstalledHooksAreRequiredForJewelsAdmission() {
        HashCode pinned = HashCode.fromString("3e146a8237a6e8bd2224aef666ce012db87467f7d201d291519fb18bf1e1d6a2");
        assertTrue(SetworksBridge.supportsJewelsEvaluation(pinned, TrackerHook.class, EvaluationHook.class));
        assertFalse(SetworksBridge.supportsJewelsEvaluation(pinned, Object.class, EvaluationHook.class));
        assertFalse(SetworksBridge.supportsJewelsEvaluation(pinned, TrackerHook.class, Object.class));
        assertFalse(SetworksBridge.supportsJewelsEvaluation(HashCode.fromInt(0), TrackerHook.class, EvaluationHook.class));
    }

    private static final class TrackerHook implements ParentEvaluation.ScanHookInstalled {}
    private static final class EvaluationHook implements ParentEvaluation.EvaluationHookInstalled {}

    private static final class FixtureRegistries implements ValidationContext {
        @Override public boolean itemExists(String id) { return id.startsWith("ancientspellcraft:") || "minecraft:stick".equals(id); }
        @Override public boolean locationExists(String id) { return true; }
        @Override public boolean oreHasEntries(String name) { return false; }
        @Override public boolean effectKindExists(String id) { return false; }
        @Override public String effectProblem(EffectSpec effect) { return null; }
        @Override public boolean conditionKindExists(String id) { return false; }
        @Override public String conditionProblem(ConditionSpec condition) { return null; }
        @Override public boolean exactNbtParses(String text) { return false; }
    }

    @Test
    void jewelledLocationsCountEachPhysicalRingAndEachDistinctExtraOnce() {
        IntegrationSet jewels = JewelsSource.SET;
        SetDefinition definition = SetworksBridge.equipment(jewels);
        assertSame(jewels, IntegrationCatalog.forItem(new ResourceLocation(JewelsSource.AMULET)));
        assertEquals(2, SetworksBridge.mirrorBonus(jewels).requirementFor(jewels.setId()).effectiveThreshold(definition));
        CompiledSet compiled = new CompiledSet(definition);
        SlotCandidate left = item("baubles:ring", "baubles:1", JewelsSource.RING);
        SlotCandidate right = item("baubles:ring", "baubles:2", JewelsSource.RING);
        SlotCandidate hook = item("setworked:jewels_hook_belt", JewelsSource.RING);
        SlotCandidate stored = item("setworked:jewels_stored_artefact", JewelsSource.RING);
        assertEquals(1, PieceAssignment.assign(compiled, Collections.singletonList(left)).size());
        assertEquals(4, PieceAssignment.assign(compiled, Arrays.asList(left, right, hook, stored,
                item("mainhand", JewelsSource.RING))).size());
    }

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

    @ParameterizedTest
    @CsvSource({"spider,bull,climb_and_jump", "bull,spider,sprint_speed",
            "slime,turtle,healing_slime", "turtle,slime,periodic_heal"})
    void cqrArmorMatchesOnlyFourPiecesFromOneFamily(String family, String other, String mirror) {
        String setId = "setworked:cqrepoured_" + family;
        IntegrationSet set = IntegrationCatalog.forSet(setId);
        assertNotNull(set);
        assertEquals(setId + "_" + mirror, set.bonusId());
        SetDefinition equipment = SetworksBridge.equipment(set);
        BonusDefinition bonus = SetworksBridge.mirrorBonus(set);
        assertTrue(bonus.effects().isEmpty());
        assertEquals(4, bonus.requirementFor(setId).effectiveThreshold(equipment));

        CompiledSet compiled = new CompiledSet(equipment);
        SlotCandidate head = item("head", "cqrepoured:helmet_" + family);
        SlotCandidate chest = item("chest", "cqrepoured:chestplate_" + family);
        SlotCandidate legs = item("legs", "cqrepoured:leggings_" + family);
        SlotCandidate feet = item("feet", "cqrepoured:boots_" + family);
        SlotCandidate similar = item("head", "cqrepoured:helmet_" + other);
        SlotCandidate carried = item("hotbar", "cqrepoured:helmet_" + family);
        assertEquals(4, PieceAssignment.assign(compiled, Arrays.asList(head, chest, legs, feet)).size());
        assertEquals(3, PieceAssignment.assign(compiled, Arrays.asList(similar, chest, legs, feet, carried)).size());
    }

    private static void assertMissingFeet(Map<String, SlotCandidate> assignment) {
        assertEquals(3, assignment.size());
        assertFalse(assignment.containsKey("feet"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"neutral", "fire", "ice", "lightning", "necromancy", "earth", "sorcery", "healing"})
    void eachSageVariantUsesOnlyItsFourNativeRegistrations(String variant) {
        assertWizardryEquipment(variant, "sage", "hat", "robe", "_nonmatching_spells", "warlock");
    }

    @ParameterizedTest
    @ValueSource(strings = {"neutral", "fire", "ice", "lightning", "necromancy", "earth", "sorcery", "healing"})
    void eachWarlockVariantUsesOnlyItsFourNativeRegistrations(String variant) {
        assertWizardryEquipment(variant, "warlock", "hood", "robe", "_full_set", "sage");
    }

    @ParameterizedTest
    @ValueSource(strings = {"neutral", "fire", "ice", "lightning", "necromancy", "earth", "sorcery", "healing"})
    void eachBattlemageVariantUsesOnlyItsFourNativeRegistrations(String variant) {
        assertWizardryEquipment(variant, "battlemage", "helmet", "chestplate", "_ward", "wizard");
    }

    private static void assertWizardryEquipment(String variant, String armorClass, String head, String body,
                                                String bonusSuffix, String otherClass) {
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
        SlotCandidate chest = item("chest", prefix + body + suffix);
        SlotCandidate leggings = item("legs", prefix + "leggings" + suffix);
        SlotCandidate boots = item("feet", prefix + "boots" + suffix);
        for (SlotCandidate piece : Arrays.asList(helmet, chest, leggings, boots)) {
            assertSame(set, IntegrationCatalog.forItem(new ResourceLocation(piece.item().registryName())));
        }
        CompiledSet compiled = new CompiledSet(equipment);
        assertEquals(4, PieceAssignment.assign(compiled, Arrays.asList(helmet, chest, leggings, boots)).size());
        assertMissingFeet(PieceAssignment.assign(compiled, Arrays.asList(helmet, chest, leggings)));
        String otherSuffix = "neutral".equals(variant) ? "_fire" : "";
        assertMissingFeet(PieceAssignment.assign(compiled, Arrays.asList(helmet, chest, leggings,
                item("feet", prefix + "boots" + otherSuffix))));
        assertMissingFeet(PieceAssignment.assign(compiled, Arrays.asList(helmet, chest, leggings,
                item("feet", "ebwizardry:" + otherClass + "_boots" + suffix))));
        assertMissingFeet(PieceAssignment.assign(compiled, Arrays.asList(helmet, chest, leggings,
                item("mainhand", prefix + "boots" + suffix))));
    }

    private static SlotCandidate item(String slot, String id) {
        return item(slot, slot, id);
    }

    private static SlotCandidate item(String slot, String key, String id) {
        return new SlotCandidate(slot, key, new ItemView() {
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
