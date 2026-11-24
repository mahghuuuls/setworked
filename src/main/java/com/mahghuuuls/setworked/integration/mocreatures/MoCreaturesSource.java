package com.mahghuuuls.setworked.integration.mocreatures;

import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.launchwrapper.Launch;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public final class MoCreaturesSource {
    public enum Readiness {
        ABSENT, UNSUPPORTED, ITEMS_UNAVAILABLE, SETTING_UNAVAILABLE, EFFECT_DISABLED, READY;

        public boolean hasVerifiedEquipment() {
            return this == READY || this == EFFECT_DISABLED || this == SETTING_UNAVAILABLE;
        }
    }

    private final Readiness installed;

    private MoCreaturesSource(Readiness installed) {
        this.installed = installed;
    }

    public static MoCreaturesSource open() {
        ModContainer mod = Loader.instance().getIndexedModList().get(ScorpionSet.SOURCE);
        if (mod == null) {
            return new MoCreaturesSource(Readiness.ABSENT);
        }
        return new MoCreaturesSource("12.5.1".equals(mod.getVersion()) ? loadSettings() : Readiness.UNSUPPORTED);
    }

    public Readiness readiness(ScorpionSet set) {
        if (installed == Readiness.ABSENT || installed == Readiness.UNSUPPORTED) {
            return installed;
        }
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            if (slot.getSlotType() != EntityEquipmentSlot.Type.ARMOR) {
                continue;
            }
            Item item = ForgeRegistries.ITEMS.getValue(set.item(slot));
            if (!(item instanceof ItemArmor) || ((ItemArmor) item).armorType != slot
                    || !ScorpionSet.ARMOR_CLASS.equals(item.getClass().getName())) {
                return Readiness.ITEMS_UNAVAILABLE;
            }
        }
        return installed;
    }

    private static Readiness loadSettings() {
        try {
            Class<?> modClass = Class.forName("drzhark.mocreatures.MoCreatures", false, Launch.classLoader);
            Object proxy = modClass.getField("proxy").get(null);
            if (proxy != null) {
                return proxy.getClass().getField("armorSetEffects").getBoolean(proxy)
                        ? Readiness.READY : Readiness.EFFECT_DISABLED;
            }
        } catch (ReflectiveOperationException | LinkageError | SecurityException failure) {
            return Readiness.SETTING_UNAVAILABLE;
        }
        return Readiness.SETTING_UNAVAILABLE;
    }
}
