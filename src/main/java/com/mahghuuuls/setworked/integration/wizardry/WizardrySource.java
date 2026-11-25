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

public final class WizardrySource {
    public static final String SOURCE = "ebwizardry";
    public static final String ARMOR_CLASS = "electroblob.wizardry.item.ItemWizardArmour";
    public static final int STOCK_SAGE_DISCOUNT_PERCENT = 20;
    private static final HashCode QUALIFIED_ARTIFACT = HashCode.fromString(
            "8a7f94dbccac622febff5111f3b3c2ba439e1d2b2c743f2a5c31fdfcd92d241c");
    public static final IntegrationSet SAGE_NEUTRAL = new IntegrationSet(SOURCE,
            "setworked:ebwizardry_sage_neutral", "setworked:ebwizardry_sage_neutral_nonmatching_spells",
            "setworked.ebwizardry_sage_neutral.cost", "sage_hat", "sage_robe", "sage_leggings", "sage_boots");

    private WizardrySource() {
    }

    public static SourceReadiness readiness(IntegrationSet set) {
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
        try {
            for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
                if (slot.getSlotType() == EntityEquipmentSlot.Type.ARMOR && !isNeutralSage(set, slot)) {
                    return SourceReadiness.unavailable(false, "the expected neutral Sage armor could not be verified");
                }
            }
        } catch (ReflectiveOperationException | LinkageError | SecurityException failure) {
            return SourceReadiness.unavailable(false, "the neutral Sage armor properties could not be read");
        }
        if (Loader.isModLoaded("jawms") || Loader.isModLoaded("ancientspellcraft")) {
            return SourceReadiness.unavailable(true, "the installed Wizardry addon combination is not qualified for Sage");
        }
        return SourceReadiness.READY;
    }

    private static boolean isNeutralSage(IntegrationSet set, EntityEquipmentSlot slot)
            throws ReflectiveOperationException {
        Item item = ForgeRegistries.ITEMS.getValue(set.item(slot));
        if (!(item instanceof ItemArmor) || ((ItemArmor) item).armorType != slot
                || !ARMOR_CLASS.equals(item.getClass().getName())) {
            return false;
        }
        Class<?> armor = item.getClass();
        Field armorClass = armor.getField("armourClass");
        Object value = armorClass.get(item);
        return value instanceof Enum<?> && "SAGE".equals(((Enum<?>) value).name())
                && armor.getField("element").get(item) == null;
    }
}
