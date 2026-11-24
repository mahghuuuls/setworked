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

    private MoCreaturesSource() {
    }

    public static Readiness readiness(ScorpionSet set) {
        ModContainer mod = Loader.instance().getIndexedModList().get(ScorpionSet.SOURCE);
        if (mod == null) {
            return Readiness.ABSENT;
        }
        if (!"12.5.1".equals(mod.getVersion())) {
            return Readiness.UNSUPPORTED;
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
