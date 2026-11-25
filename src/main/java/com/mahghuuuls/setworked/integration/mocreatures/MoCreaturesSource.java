package com.mahghuuuls.setworked.integration.mocreatures;

import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.SourceReadiness;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.launchwrapper.Launch;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public final class MoCreaturesSource {
    private final SourceReadiness installed;

    private MoCreaturesSource(SourceReadiness installed) {
        this.installed = installed;
    }

    public static MoCreaturesSource open() {
        ModContainer mod = Loader.instance().getIndexedModList().get(ScorpionSet.SOURCE);
        if (mod == null) {
            return new MoCreaturesSource(SourceReadiness.ABSENT);
        }
        if (!"12.5.1".equals(mod.getVersion())) {
            return new MoCreaturesSource(
                    SourceReadiness.unavailable(false, "this Mo' Creatures version has no verified integration"));
        }
        return new MoCreaturesSource(loadSettings());
    }

    public SourceReadiness readiness(IntegrationSet set) {
        if (!installed.hasVerifiedEquipment()) {
            return installed;
        }
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            if (slot.getSlotType() != EntityEquipmentSlot.Type.ARMOR) {
                continue;
            }
            Item item = ForgeRegistries.ITEMS.getValue(set.item(slot));
            if (!(item instanceof ItemArmor) || ((ItemArmor) item).armorType != slot
                    || !ScorpionSet.ARMOR_CLASS.equals(item.getClass().getName())) {
                return SourceReadiness.unavailable(false, "the expected armor items or slots could not be verified");
            }
        }
        return installed;
    }

    private static SourceReadiness loadSettings() {
        try {
            Class<?> modClass = Class.forName("drzhark.mocreatures.MoCreatures", false, Launch.classLoader);
            Object proxy = modClass.getField("proxy").get(null);
            if (proxy != null) {
                return proxy.getClass().getField("armorSetEffects").getBoolean(proxy)
                        ? SourceReadiness.READY : SourceReadiness.unavailable(true, "Mo' Creatures ArmorSetEffects is off");
            }
        } catch (ReflectiveOperationException | LinkageError | SecurityException failure) {
            return SourceReadiness.unavailable(true, "Mo' Creatures ArmorSetEffects could not be read");
        }
        return SourceReadiness.unavailable(true, "Mo' Creatures ArmorSetEffects could not be read");
    }
}
