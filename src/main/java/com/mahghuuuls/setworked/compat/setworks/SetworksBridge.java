package com.mahghuuuls.setworked.compat.setworks;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.mahghuuuls.setworked.Tags;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.wizardry.JewelsSource;
import com.mahghuuuls.setworks.SetworksMod;
import com.mahghuuuls.setworks.api.BonusBuilder;
import com.mahghuuuls.setworks.api.DefinitionSource;
import com.mahghuuuls.setworks.api.ILocation;
import com.mahghuuuls.setworks.api.ItemFilter;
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
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public final class SetworksBridge {
    private static final DefinitionSource OWNER = DefinitionSource.mod(Tags.MOD_ID);
    private static final HashCode JEWELS_PARENT = HashCode.fromString(
            "3e146a8237a6e8bd2224aef666ce012db87467f7d201d291519fb18bf1e1d6a2");

    private SetworksBridge() {
    }

    public static RegistrationResult register(IntegrationSet set, boolean mirror) {
        RegistrationResult result = SetworksApi.registerSet(equipment(set), OWNER);
        if (!result.isOk() || !mirror) {
            return result;
        }
        return SetworksApi.registerBonus(mirrorBonus(set), OWNER);
    }

    public static RegistrationResult registerJewelsLocations(JewelsSource source) {
        RegistrationResult result = SetworksApi.registerLocation(jewelLocation(JewelsEvaluation.HOOK_BELT,
                player -> JewelsEvaluation.locations(source, player).hook));
        return result.isOk() ? SetworksApi.registerLocation(jewelLocation(JewelsEvaluation.STORED_ARTEFACT,
                player -> JewelsEvaluation.locations(source, player).stored)) : result;
    }

    public static boolean supportsJewelsEvaluation() {
        ModContainer parent = Loader.instance().getIndexedModList().get("setworks");
        try {
            return parent != null && supportsJewelsEvaluation(Files.asByteSource(parent.getSource()).hash(Hashing.sha256()),
                    PlayerStateTracker.class, Evaluator.class);
        } catch (IOException | LinkageError | RuntimeException failure) {
            return false;
        }
    }

    static boolean supportsJewelsEvaluation(HashCode parent, Class<?> tracker, Class<?> evaluator) {
        return JEWELS_PARENT.equals(parent) && JewelsEvaluation.hooksInstalled(tracker, evaluator);
    }

    public static void bindFinalJewels(JewelsSource source) {
        if (source != null && eligible(JewelsSource.SET)) {
            JewelsEvaluation.bind(source);
        }
    }

    private static ILocation jewelLocation(String id, Function<EntityPlayer, ItemStack> reader) {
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
        BonusBuilder bonus = BonusBuilder.bonus(set.bonusId()).description(set.descriptionKey());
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
        FrozenDefinitions.Entry<SetDefinition> entry = definitions().setEntry(set.setId());
        return entry != null && entry.enabled() && matchesEquipment(set, entry.definition(), entry.source());
    }

    static boolean matchesEquipment(IntegrationSet set, SetDefinition effective, DefinitionSource owner) {
        if (set == JewelsSource.SET && !OWNER.equals(owner)) {
            return false;
        }
        SetDefinition expected = equipment(set);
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

    public static boolean isAuthoredReplacement(IntegrationSet set) {
        FrozenDefinitions.Entry<BonusDefinition> entry = definitions().bonusEntry(set.bonusId());
        return entry != null && entry.enabled() && !OWNER.equals(entry.source());
    }

    private static FrozenDefinitions definitions() {
        return SetworksMod.runtime().registry().definitions();
    }

    static SetDefinition equipment(IntegrationSet set) {
        if (set == JewelsSource.SET) {
            return SetBuilder.set(set.setId()).displayName(set.titleKey())
                    .piece(PieceBuilder.piece("first_ring").at("baubles:ring").accept(JewelsSource.RING))
                    .piece(PieceBuilder.piece("second_ring").at("baubles:ring").accept(JewelsSource.RING))
                    .piece(PieceBuilder.piece("amulet").at("baubles:amulet").accept(JewelsSource.AMULET))
                    .piece(PieceBuilder.piece("orb").at("baubles:charm").accept(JewelsSource.ORB))
                    .piece(extraJewel("hook_belt", JewelsEvaluation.HOOK_BELT))
                    .piece(extraJewel("stored_artefact", JewelsEvaluation.STORED_ARTEFACT)).build();
        }
        return SetBuilder.set(set.setId()).displayName(set.titleKey()).armor(
                ItemFilter.item(set.item(EntityEquipmentSlot.HEAD).toString()),
                ItemFilter.item(set.item(EntityEquipmentSlot.CHEST).toString()),
                ItemFilter.item(set.item(EntityEquipmentSlot.LEGS).toString()),
                ItemFilter.item(set.item(EntityEquipmentSlot.FEET).toString())).build();
    }

    private static PieceBuilder extraJewel(String name, String location) {
        return PieceBuilder.piece(name).at(location).accept(JewelsSource.RING)
                .accept(JewelsSource.AMULET).accept(JewelsSource.ORB);
    }
}
