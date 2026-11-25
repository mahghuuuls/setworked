package com.mahghuuuls.setworked.integration.wizardry;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.mahghuuuls.setworked.integration.IntegrationSet;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class WizardrySource {
    public static final String SOURCE = "ebwizardry";
    public static final String ARMOR_CLASS = "electroblob.wizardry.item.ItemWizardArmour";
    public static final int STOCK_SAGE_DISCOUNT_PERCENT = 20;
    private static final HashCode QUALIFIED_ARTIFACT = HashCode.fromString(
            "8a7f94dbccac622febff5111f3b3c2ba439e1d2b2c743f2a5c31fdfcd92d241c");
    public static final IntegrationSet SAGE_NEUTRAL = sage("neutral", "");
    public static final List<IntegrationSet> SAGE_SETS;
    private static final Map<IntegrationSet, String> SAGE_ELEMENTS = new LinkedHashMap<>();

    static {
        SAGE_ELEMENTS.put(SAGE_NEUTRAL, null);
        for (String element : new String[]{"fire", "ice", "lightning", "necromancy", "earth", "sorcery", "healing"}) {
            SAGE_ELEMENTS.put(sage(element, "_" + element), element);
        }
        SAGE_SETS = Collections.unmodifiableList(new ArrayList<>(SAGE_ELEMENTS.keySet()));
    }

    private final SourceReadiness artifact;
    private final SourceReadiness provider;

    private WizardrySource(SourceReadiness artifact, SourceReadiness provider) {
        this.artifact = artifact;
        this.provider = provider;
    }

    public static WizardrySource open() {
        SourceReadiness artifact = verifyArtifact();
        return new WizardrySource(artifact, artifact == SourceReadiness.READY ? provider() : artifact);
    }

    private static SourceReadiness verifyArtifact() {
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

    public SourceReadiness readiness(IntegrationSet set) {
        if (artifact != SourceReadiness.READY) {
            return artifact;
        }
        try {
            for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
                if (slot.getSlotType() == EntityEquipmentSlot.Type.ARMOR && !isExpectedSage(set, slot)) {
                    return SourceReadiness.unavailable(false, "the expected Sage armor could not be verified");
                }
            }
        } catch (ReflectiveOperationException | LinkageError | SecurityException failure) {
            return SourceReadiness.unavailable(false, "the Sage armor properties could not be read");
        }
        return provider;
    }

    private static SourceReadiness provider() {
        if (Loader.isModLoaded("ancientspellcraft")) {
            return SourceReadiness.unavailable(true, "the installed Ancient Spellcraft combination is not qualified for Sage");
        }
        if (Loader.isModLoaded(JawmsSource.MOD_ID)) {
            return JawmsSource.isQualified() ? SourceReadiness.JAWMS_SAGE
                    : SourceReadiness.unavailable(true, "the installed JAWMS artifact is not qualified for Sage");
        }
        return SourceReadiness.READY;
    }

    private static boolean isExpectedSage(IntegrationSet set, EntityEquipmentSlot slot)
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
        String expected = SAGE_ELEMENTS.get(set);
        return value instanceof Enum<?> && "SAGE".equals(((Enum<?>) value).name())
                && (expected == null ? element == null
                        : element instanceof Enum<?> && expected.equalsIgnoreCase(((Enum<?>) element).name()));
    }

    private static IntegrationSet sage(String variant, String suffix) {
        String id = "setworked:ebwizardry_sage_" + variant;
        return new IntegrationSet(SOURCE, id, id + "_nonmatching_spells", "setworked.ebwizardry_sage.cost",
                "sage_hat" + suffix, "sage_robe" + suffix, "sage_leggings" + suffix, "sage_boots" + suffix);
    }
}
