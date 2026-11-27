package com.mahghuuuls.setworked.integration.wizardry;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.SourcePresentation;
import com.mahghuuuls.setworked.integration.SourceReadiness;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class WizardrySource {
    public static final String SOURCE = "ebwizardry";
    public static final String ARMOR_CLASS = "electroblob.wizardry.item.ItemWizardArmour";
    public static final int STOCK_SAGE_DISCOUNT_PERCENT = 20;
    public static final int STOCK_WARLOCK_SPEED_PERCENT = 20;
    private static final HashCode QUALIFIED_ARTIFACT = HashCode.fromString(
            "8a7f94dbccac622febff5111f3b3c2ba439e1d2b2c743f2a5c31fdfcd92d241c");
    private static final Map<IntegrationSet, String> ELEMENTS = new HashMap<>();
    public static final List<IntegrationSet> SAGE_SETS =
            armorFamily("sage", "hat", "robe", "_nonmatching_spells", "setworked.ebwizardry_sage.cost");
    public static final List<IntegrationSet> WARLOCK_SETS =
            armorFamily("warlock", "hood", "robe", "_full_set", "setworked.ebwizardry_warlock.speed");
    public static final List<IntegrationSet> BATTLEMAGE_SETS =
            armorFamily("battlemage", "helmet", "chestplate", "_ward", "setworked.ebwizardry_battlemage.ward");
    public static final IntegrationSet SAGE_NEUTRAL = SAGE_SETS.get(0);
    public static final IntegrationSet WARLOCK_NEUTRAL = WARLOCK_SETS.get(0);

    private final SourceReadiness artifact;
    private final SourceReadiness sageProvider;
    private final SourceReadiness warlockProvider;
    private final SourceReadiness battlemageProvider;

    private WizardrySource(SourceReadiness artifact, SourceReadiness sageProvider, SourceReadiness warlockProvider,
                           SourceReadiness battlemageProvider) {
        this.artifact = artifact;
        this.sageProvider = sageProvider;
        this.warlockProvider = warlockProvider;
        this.battlemageProvider = battlemageProvider;
    }

    public static WizardrySource open() {
        SourceReadiness artifact = verifyArtifact();
        if (artifact != SourceReadiness.READY) {
            return new WizardrySource(artifact, artifact, artifact, artifact);
        }
        boolean jawmsLoaded = Loader.isModLoaded(JawmsSource.MOD_ID);
        boolean jawmsQualified = jawmsLoaded && JawmsSource.isQualified();
        SourceReadiness warlock = jawmsLoaded && !jawmsQualified
                ? SourceReadiness.unavailable(true, "the installed JAWMS artifact is not qualified for Warlock")
                : AncientSpellcraftSource.warlockProfile();
        return new WizardrySource(artifact, sageProvider(jawmsLoaded, jawmsQualified), warlock,
                battlemageProvider(jawmsLoaded, jawmsQualified));
    }

    static SourceReadiness verifyArtifact() {
        ModContainer mod = Loader.instance().getIndexedModList().get(SOURCE);
        if (mod == null) {
            return SourceReadiness.ABSENT;
        }
        if (!"4.3.19".equals(mod.getVersion())) {
            return SourceReadiness.unavailable(false, "this Wizardry version has no verified integration");
        }
        try {
            if (!QUALIFIED_ARTIFACT.equals(Files.asByteSource(mod.getSource()).hash(Hashing.sha256()))) {
                return SourceReadiness.unavailable(false, "the Wizardry JAR does not match the qualified artifact");
            }
        } catch (IOException | SecurityException failure) {
            return SourceReadiness.unavailable(false, "the Wizardry JAR could not be verified");
        }
        return SourceReadiness.READY;
    }

    public SourcePresentation sagePresentation() {
        return sageProvider.presentation();
    }

    public SourceReadiness readiness(IntegrationSet set) {
        if (artifact != SourceReadiness.READY) {
            return artifact;
        }
        boolean warlock = WARLOCK_SETS.contains(set);
        boolean battlemage = BATTLEMAGE_SETS.contains(set);
        String armorClass = battlemage ? "BATTLEMAGE" : warlock ? "WARLOCK" : "SAGE";
        try {
            for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
                if (slot.getSlotType() == EntityEquipmentSlot.Type.ARMOR && !isExpectedArmor(set, slot, armorClass)) {
                    return SourceReadiness.unavailable(false, "the expected Wizardry armor could not be verified");
                }
            }
        } catch (ReflectiveOperationException | LinkageError | SecurityException failure) {
            return SourceReadiness.unavailable(false, "the Wizardry armor properties could not be read");
        }
        return battlemage ? battlemageProvider : warlock ? warlockProvider : sageProvider;
    }

    private static SourceReadiness battlemageProvider(boolean jawmsLoaded, boolean jawmsQualified) {
        if (jawmsLoaded && !jawmsQualified) {
            return SourceReadiness.unavailable(true, "the installed JAWMS artifact is not qualified for Battlemage Ward");
        }
        ModContainer ancient = Loader.instance().getIndexedModList().get(AncientSpellcraftSource.MOD_ID);
        try {
            if (ancient == null || AncientSpellcraftSource.matchesArtifact(ancient)) {
                return SourceReadiness.READY;
            }
        } catch (IOException | SecurityException failure) {
            return SourceReadiness.unavailable(true, "the Ancient Spellcraft artifact could not be verified for Battlemage Ward");
        }
        return SourceReadiness.unavailable(true, "the installed Ancient Spellcraft artifact is not qualified for Battlemage Ward");
    }

    private static SourceReadiness sageProvider(boolean jawmsLoaded, boolean jawmsQualified) {
        if (jawmsLoaded && !jawmsQualified) {
            return SourceReadiness.unavailable(true, "the installed JAWMS artifact is not qualified for Sage");
        }
        ModContainer ancient = Loader.instance().getIndexedModList().get(AncientSpellcraftSource.MOD_ID);
        if (ancient == null) {
            return jawmsQualified ? SourceReadiness.JAWMS_SAGE : SourceReadiness.READY;
        }
        if (jawmsQualified) {
            try {
                if (AncientSpellcraftSource.matchesArtifact(ancient)) {
                    return SourceReadiness.JAWMS_ANCIENT_SAGE;
                }
            } catch (IOException | SecurityException failure) {
                return SourceReadiness.unavailable(true, "the Ancient Spellcraft artifact could not be verified for Sage");
            }
        }
        return SourceReadiness.unavailable(true, "the installed Ancient Spellcraft combination is not qualified for Sage");
    }

    private static boolean isExpectedArmor(IntegrationSet set, EntityEquipmentSlot slot, String expectedClass)
            throws ReflectiveOperationException {
        Item item = ForgeRegistries.ITEMS.getValue(set.item(slot));
        if (!(item instanceof ItemArmor) || ((ItemArmor) item).armorType != slot
                || !ARMOR_CLASS.equals(item.getClass().getName())) {
            return false;
        }
        Class<?> armor = item.getClass();
        Field armorClass = armor.getField("armourClass");
        Object value = armorClass.get(item);
        Object element = armor.getField("element").get(item);
        String expected = ELEMENTS.get(set);
        return value instanceof Enum<?> && expectedClass.equals(((Enum<?>) value).name())
                && (expected == null ? element == null
                        : element instanceof Enum<?> && expected.equalsIgnoreCase(((Enum<?>) element).name()));
    }

    private static List<IntegrationSet> armorFamily(String family, String head, String chest,
                                                     String bonusSuffix, String key) {
        List<IntegrationSet> sets = new ArrayList<>();
        for (String variant : new String[]{"neutral", "fire", "ice", "lightning", "necromancy", "earth", "sorcery", "healing"}) {
            String element = "neutral".equals(variant) ? null : variant;
            String suffix = element == null ? "" : "_" + element;
            String id = "setworked:ebwizardry_" + family + "_" + variant;
            IntegrationSet set = new IntegrationSet(SOURCE, id, id + bonusSuffix, key,
                    family + "_" + head + suffix, family + "_" + chest + suffix,
                    family + "_leggings" + suffix, family + "_boots" + suffix);
            ELEMENTS.put(set, element);
            sets.add(set);
        }
        return Collections.unmodifiableList(sets);
    }
}
