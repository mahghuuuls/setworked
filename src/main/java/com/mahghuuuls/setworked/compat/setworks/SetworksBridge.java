package com.mahghuuuls.setworked.compat.setworks;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.mahghuuuls.setworked.Tags;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.aether.AetherSource;
import com.mahghuuuls.setworked.integration.wizardry.JewelsSource;
import com.mahghuuuls.setworks.SetworksMod;
import com.mahghuuuls.setworks.api.BonusBuilder;
import com.mahghuuuls.setworks.api.DefinitionSource;
import com.mahghuuuls.setworks.api.ILocation;
import com.mahghuuuls.setworks.api.PieceBuilder;
import com.mahghuuuls.setworks.api.RegistrationResult;
import com.mahghuuuls.setworks.api.SetBuilder;
import com.mahghuuuls.setworks.api.SetworksApi;
import com.mahghuuuls.setworks.api.SlotStack;
import com.mahghuuuls.setworks.api.definition.BonusDefinition;
import com.mahghuuuls.setworks.api.definition.PieceDefinition;
import com.mahghuuuls.setworks.api.definition.SetDefinition;
import com.mahghuuuls.setworks.core.definition.FrozenDefinitions;
import com.mahghuuuls.setworks.core.eval.Evaluator;
import com.mahghuuuls.setworks.core.eval.PlayerStateTracker;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public final class SetworksBridge {
    private static final DefinitionSource OWNER = DefinitionSource.mod(Tags.MOD_ID);
    private static final EntityEquipmentSlot[] ARMOR_SLOTS = {EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST,
            EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET};
    private static final HashCode EVALUATION_PARENT = HashCode.fromString(
            "3e146a8237a6e8bd2224aef666ce012db87467f7d201d291519fb18bf1e1d6a2");

    private SetworksBridge() {
    }

    public static RegistrationResult register(IntegrationSet set, Set<String> mirrors, String accessoryLocation) {
        RegistrationResult result = SetworksApi.registerSet(equipment(set, accessoryLocation), OWNER);
        if (!result.isOk()) {
            return result;
        }
        for (Map.Entry<String, String> entry : set.mirrors().entrySet()) {
            if (!mirrors.contains(entry.getKey())) {
                continue;
            }
            result = SetworksApi.registerBonus(mirrorBonus(set, entry.getKey(), entry.getValue()), OWNER);
            if (!result.isOk()) {
                return result;
            }
        }
        return result;
    }

    public static RegistrationResult registerJewelsLocations(JewelsSource source) {
        RegistrationResult result = SetworksApi.registerLocation(accessoryLocation(ParentEvaluation.HOOK_BELT,
                player -> ParentEvaluation.locations(source, player).hook));
        return result.isOk() ? SetworksApi.registerLocation(accessoryLocation(ParentEvaluation.STORED_ARTEFACT,
                player -> ParentEvaluation.locations(source, player).stored)) : result;
    }

    public static RegistrationResult registerNativeAetherLocation(AetherSource source) {
        return SetworksApi.registerLocation(accessoryLocation(AetherSource.NATIVE_LOCATION,
                player -> ParentEvaluation.nativeGlove(source, player)));
    }

    public static boolean supportsJewelsEvaluation() {
        try {
            return supportsJewelsEvaluation(ParentArchive.HASH, PlayerStateTracker.class, Evaluator.class);
        } catch (LinkageError | RuntimeException failure) {
            return false;
        }
    }

    public static boolean supportsAetherEvaluation(boolean bridged) {
        try {
            return supportsAetherEvaluation(ParentArchive.HASH, PlayerStateTracker.class, Evaluator.class, bridged);
        } catch (LinkageError | RuntimeException failure) {
            return false;
        }
    }

    static boolean supportsAetherEvaluation(HashCode parent, Class<?> tracker, Class<?> evaluator, boolean bridged) {
        return supportsJewelsEvaluation(parent, tracker, evaluator) && (!bridged
                || ParentEvaluation.AetherCandidateHookInstalled.class.isAssignableFrom(evaluator));
    }

    private static final class ParentArchive {
        private static final HashCode HASH = hash();

        private static HashCode hash() {
            ModContainer parent = Loader.instance().getIndexedModList().get("setworks");
            try {
                return parent == null ? null : Files.asByteSource(parent.getSource()).hash(Hashing.sha256());
            } catch (IOException | RuntimeException failure) {
                return null;
            }
        }
    }

    static boolean supportsJewelsEvaluation(HashCode parent, Class<?> tracker, Class<?> evaluator) {
        return EVALUATION_PARENT.equals(parent) && ParentEvaluation.hooksInstalled(tracker, evaluator);
    }

    public static void bindFinalJewels(JewelsSource source) {
        if (source != null && eligible(JewelsSource.SET)) {
            ParentEvaluation.bind(source);
        }
    }

    public static void bindFinalAether(AetherSource source, Collection<IntegrationSet> eligibleSets) {
        ParentEvaluation.bindAether(source, eligibleSets);
    }

    private static ILocation accessoryLocation(String id, Function<EntityPlayer, ItemStack> reader) {
        return new ILocation() {
            @Override
            public String id() {
                return id;
            }

            @Override
            public DefinitionSource source() {
                return OWNER;
            }

            @Override
            public List<SlotStack> read(EntityPlayer player) {
                ItemStack stack = reader.apply(player);
                return stack.isEmpty() ? Collections.emptyList() : Collections.singletonList(new SlotStack(id, stack));
            }
        };
    }

    static BonusDefinition mirrorBonus(IntegrationSet set) {
        return mirrorBonus(set, set.bonusId(), set.descriptionKey());
    }

    private static BonusDefinition mirrorBonus(IntegrationSet set, String id, String description) {
        BonusBuilder bonus = BonusBuilder.bonus(id).description(description);
        if (set.activationThreshold() > 0) {
            bonus.requires(set.setId(), set.activationThreshold());
        } else {
            bonus.requiresAll(set.setId());
        }
        return bonus
                .condition("setworked:source_owned", (player, context) -> false)
                .conditionInterval(Integer.MAX_VALUE)
                .build();
    }

    public static boolean eligible(IntegrationSet set) {
        return eligible(set, null);
    }

    public static boolean eligible(IntegrationSet set, String accessoryLocation) {
        FrozenDefinitions.Entry<SetDefinition> entry = definitions().setEntry(set.setId());
        return entry != null && entry.enabled()
                && matchesEquipment(set, entry.definition(), entry.source(), accessoryLocation);
    }

    static boolean matchesEquipment(IntegrationSet set, SetDefinition effective, DefinitionSource owner) {
        return matchesEquipment(set, effective, owner, null);
    }

    static boolean matchesEquipment(IntegrationSet set, SetDefinition effective, DefinitionSource owner,
                                    String accessoryLocation) {
        if ((set == JewelsSource.SET || set.accessory() != null) && !OWNER.equals(owner)) {
            return false;
        }
        SetDefinition expected = equipment(set, accessoryLocation);
        if (effective == null || effective.thresholdMode() != expected.thresholdMode()
                || effective.pieces().size() != expected.pieces().size()) {
            return false;
        }

        for (PieceDefinition piece : expected.pieces()) {
            PieceDefinition actual = effective.piece(piece.name());
            if (actual == null || !actual.locations().equals(piece.locations())
                    || !actual.alternatives().equals(piece.alternatives())) {
                return false;
            }
        }
        return true;
    }

    public static int authoredMirrorMask(IntegrationSet set) {
        int mask = 0;
        int index = 0;
        for (String id : set.mirrors().keySet()) {
            FrozenDefinitions.Entry<BonusDefinition> entry = definitions().bonusEntry(id);
            if (entry != null && entry.enabled() && !OWNER.equals(entry.source())) {
                mask |= 1 << index;
            }
            index++;
        }
        return mask;
    }

    public static boolean isAuthoredReplacement(IntegrationSet set) {
        return authoredMirrorMask(set) != 0;
    }

    private static FrozenDefinitions definitions() {
        return SetworksMod.runtime().registry().definitions();
    }

    static SetDefinition equipment(IntegrationSet set) {
        return equipment(set, null);
    }

    static SetDefinition equipment(IntegrationSet set, String accessoryLocation) {
        if (set == JewelsSource.SET) {
            return SetBuilder.set(set.setId()).displayName(set.titleKey())
                    .piece(PieceBuilder.piece("first_ring").at("baubles:ring").accept(JewelsSource.RING))
                    .piece(PieceBuilder.piece("second_ring").at("baubles:ring").accept(JewelsSource.RING))
                    .piece(PieceBuilder.piece("amulet").at("baubles:amulet").accept(JewelsSource.AMULET))
                    .piece(PieceBuilder.piece("orb").at("baubles:charm").accept(JewelsSource.ORB))
                    .piece(extraJewel("hook_belt", ParentEvaluation.HOOK_BELT))
                    .piece(extraJewel("stored_artefact", ParentEvaluation.STORED_ARTEFACT)).build();
        }
        SetBuilder equipment = SetBuilder.set(set.setId()).displayName(set.titleKey());
        for (EntityEquipmentSlot slot : ARMOR_SLOTS) {
            ResourceLocation item = set.item(slot);
            if (item != null) {
                equipment.piece(PieceBuilder.piece(slot.getName()).at(slot.getName()).accept(item.toString()));
            }
        }
        if (set.accessory() != null) {
            equipment.piece(PieceBuilder.piece(AetherSource.GLOVE_PIECE).at(accessoryLocation)
                    .accept(set.accessory().toString()));
        }
        return equipment.build();
    }

    private static PieceBuilder extraJewel(String name, String location) {
        return PieceBuilder.piece(name).at(location).accept(JewelsSource.RING)
                .accept(JewelsSource.AMULET).accept(JewelsSource.ORB);
    }
}
