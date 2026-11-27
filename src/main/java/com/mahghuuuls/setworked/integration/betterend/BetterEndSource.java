package com.mahghuuuls.setworked.integration.betterend;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.SourceReadiness;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.io.IOException;
import java.util.Collections;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public final class BetterEndSource {
    public static final String MOD_ID = "betterendforge";
    public static final String BLINDNESS_ATTRIBUTE = "attribute.name.generic.blindness_resistance";
    public static final IntegrationSet CRYSTALITE = new IntegrationSet(MOD_ID, "setworked:betterendforge_crystalite",
            Collections.singletonMap("setworked:betterendforge_crystalite_regeneration",
                    "setworked.betterendforge_crystalite.regeneration"),
            "crystalite_helmet", "crystalite_chestplate", "crystalite_leggings", "crystalite_boots", null, true);

    private static final String CRYSTALITE_ARMOR = "mod.beethoven92.betterendforge.common.item.CrystaliteArmor";
    private static final UUID HELMET_MODIFIER = UUID.fromString("ed88885e-1882-4989-a4b3-8aa32e2b02d3");
    private static final HashCode VERIFIED_ARTIFACT = HashCode.fromString(
            "04c4ab287c203f51bb12ade6c22e453f0bdc3a7104cd226612aef6eadc3c7dca");

    private BetterEndSource() {
    }

    public static boolean hasOriginalHelmetModifier(ItemStack stack) {
        if (!CRYSTALITE.armor().get(EntityEquipmentSlot.HEAD).equals(stack.getItem().getRegistryName())
                || !CRYSTALITE_ARMOR.equals(stack.getItem().getClass().getName())
                || (stack.hasTagCompound() && stack.getTagCompound().hasKey("AttributeModifiers"))) {
            return false;
        }
        Collection<AttributeModifier> modifiers = stack.getAttributeModifiers(EntityEquipmentSlot.HEAD)
                .get(BLINDNESS_ATTRIBUTE);
        if (modifiers.size() != 1) {
            return false;
        }
        AttributeModifier modifier = modifiers.iterator().next();
        return HELMET_MODIFIER.equals(modifier.getID()) && "Helmet blindness resistance".equals(modifier.getName())
                && modifier.getOperation() == 0 && modifier.getAmount() == 1.0;
    }

    public static SourceReadiness readiness() {
        ModContainer mod = Loader.instance().getIndexedModList().get(MOD_ID);
        if (mod == null) {
            return SourceReadiness.ABSENT;
        }
        try {
            if (!"1.1.1".equals(mod.getVersion())
                    || !VERIFIED_ARTIFACT.equals(Files.asByteSource(mod.getSource()).hash(Hashing.sha256()))) {
                return SourceReadiness.unavailable(false, "the installed BetterEnd artifact is outside the verified 1.3.9 profile");
            }
        } catch (IOException | RuntimeException failure) {
            return SourceReadiness.unavailable(false, "the installed BetterEnd artifact could not be read");
        }

        for (Map.Entry<EntityEquipmentSlot, ResourceLocation> piece : CRYSTALITE.armor().entrySet()) {
            Item item = ForgeRegistries.ITEMS.getValue(piece.getValue());
            if (!(item instanceof ItemArmor) || ((ItemArmor) item).armorType != piece.getKey()
                    || !CRYSTALITE_ARMOR.equals(item.getClass().getName())) {
                return SourceReadiness.unavailable(false, "the expected Crystalite armor could not be verified");
            }
        }
        return SourceReadiness.READY;
    }
}
