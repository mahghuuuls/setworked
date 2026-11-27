package com.mahghuuuls.setworked.integration.aether;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.SourceReadiness;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.items.IItemHandler;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

public final class AetherSource {
    public static final String MOD_ID = "aether_legacy";
    public static final String BRIDGE_MOD_ID = "aether_baubles";
    public static final String RING_LOCATION = "baubles:ring";
    public static final String NATIVE_LOCATION = "setworked:aether_glove";
    public static final String GLOVE_PIECE = "glove";

    private static final String AETHER = "com.gildedgames.the_aether.";
    private static final HashCode AETHER_ARCHIVE = HashCode.fromString(
            "ed6df388e0c696dc527ed078d4ca0a3361e6014c2b0801aef1c140eeb0f2ceb8");
    private static final HashCode BRIDGE_ARCHIVE = HashCode.fromString(
            "5baeb0a7c7959dc9677d8cbb32dd763fc783c6d1be95a0423890784be5717420");
    private static final HashCode CLASSIC_BAUBLES = HashCode.fromString(
            "b32010b2f2778aa1188585e7ead91ad46d4cb2c715f9c778a61848ba7fe51f8d");
    private static final int LOGICAL_GLOVE = 6;
    private static final String[] RING_KEYS = {"baubles:1", "baubles:2"};
    public static final IntegrationSet NEPTUNE = armor("neptune", "liquid_movement");
    public static final IntegrationSet GRAVITITE = armor("gravitite", "jump", "fall_immunity");
    public static final IntegrationSet PHOENIX = armor("phoenix", "fire_immunity", "liquid_movement");
    public static final IntegrationSet OBSIDIAN = armor("obsidian", "damage_reduction");
    public static final IntegrationSet VALKYRIE = armor("valkyrie", "flight", "fall_immunity");

    private final Bindings bindings;
    private final SourceReadiness startup;
    private volatile boolean glovesUseRings;

    private AetherSource(Bindings bindings, SourceReadiness startup, boolean glovesUseRings) {
        this.bindings = bindings;
        this.startup = startup;
        this.glovesUseRings = glovesUseRings;
    }

    private static IntegrationSet armor(String family, String... effects) {
        String id = "setworked:aether_legacy_" + family;
        Map<String, String> mirrors = new LinkedHashMap<>();
        for (String effect : effects) {
            String bonus = id + "_" + effect;
            mirrors.put(bonus, bonus.replace(':', '.') + ".description");
        }
        return new IntegrationSet(MOD_ID, id, mirrors, family + "_helmet", family + "_chestplate",
                family + "_leggings", family + "_boots", family + "_gloves", true);
    }

    public static AetherSource open() {
        Map<String, ModContainer> loaded = Loader.instance().getIndexedModList();
        ModContainer aether = loaded.get(MOD_ID);
        if (aether == null) {
            return new AetherSource(null, SourceReadiness.ABSENT, false);
        }
        ModContainer bridge = loaded.get(BRIDGE_MOD_ID);
        ModContainer provider = loaded.get("baubles");
        try {
            if (!matches(aether, "1.5.4.1", AETHER_ARCHIVE)) {
                return unavailable("the installed Aether artifact is outside the verified 1.5.4.1 profile");
            }
            if (bridge != null && !matches(bridge, "2.0.1", BRIDGE_ARCHIVE)) {
                return unavailable("the installed The Aether's Baubles bridge is outside the verified 2.0.1 profile");
            }
            if ((bridge != null || provider != null) && !matches(provider, "1.5.2", CLASSIC_BAUBLES)) {
                String name = provider == null ? "no Baubles provider" : provider.getName() + " " + provider.getVersion();
                return unavailable((bridge == null ? "Aether" : "The Aether's Baubles 2.0.1") + " with " + name
                        + " cannot verify the source-selected glove; use native Aether or classic Baubles 1.5.2 with RING");
            }
            Bindings bindings = new Bindings(bridge != null);
            boolean rings = bindings.ringSetting();
            SourceReadiness readiness = rings ? SourceReadiness.READY : SourceReadiness.unavailable(false,
                    "The Aether's Baubles 2.0.1 requires its effective glove type to be RING");
            return new AetherSource(bindings, readiness, rings);
        } catch (IOException | ReflectiveOperationException | RuntimeException | LinkageError failure) {
            return unavailable("the Aether glove inventory or bridge binding could not be verified");
        }
    }

    private static boolean matches(ModContainer mod, String version, HashCode sha256) throws IOException {
        return mod != null && version.equals(mod.getVersion())
                && sha256.equals(Files.asByteSource(mod.getSource()).hash(Hashing.sha256()));
    }

    private static AetherSource unavailable(String reason) {
        return new AetherSource(null, SourceReadiness.unavailable(false, reason), false);
    }

    public SourceReadiness readiness() {
        return startup;
    }

    public boolean hasVerifiedTooltipSource() {
        return bindings != null;
    }

    public boolean bridged() {
        return bindings != null && bindings.gloveType != null;
    }

    public String location() {
        return bridged() ? RING_LOCATION : NATIVE_LOCATION;
    }

    public void refreshSettings() {
        try {
            glovesUseRings = bindings.ringSetting();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            glovesUseRings = false;
        }
    }

    public Glove readGlove(EntityPlayer player) {
        if (!glovesUseRings) {
            return Glove.unavailable("the effective Aether bridge glove type is unavailable or is outside RING");
        }
        try {
            Object aether = player.getCapability(bindings.aether, null);
            IInventory inventory = aether == null ? null : (IInventory) bindings.inventory.invoke(aether);
            if (inventory == null || inventory.getSizeInventory() <= LOGICAL_GLOVE
                    || inventory.getClass() != bindings.inventoryClass) {
                return Glove.unavailable("the Aether accessory inventory could not be verified");
            }
            ItemStack selected = inventory.getStackInSlot(LOGICAL_GLOVE);
            if (!selected.isEmpty() && !bindings.isGlove(selected)) {
                return Glove.unavailable("Aether selected an item outside its glove type");
            }
            if (bridged()) {
                IItemHandler rings = (IItemHandler) player.getCapability(bindings.baubles, null);
                if (rings == null || rings.getSlots() <= 2) {
                    return Glove.unavailable("classic Baubles ring slots could not be read");
                }
                ItemStack first = rings.getStackInSlot(1);
                ItemStack second = rings.getStackInSlot(2);
                if (selected.isEmpty()) {
                    return bindings.isGlove(first) || bindings.isGlove(second)
                            ? Glove.unavailable("Aether did not select a glove held in a classic ring") : Glove.EMPTY;
                }
                return selectedRing(selected, first, second);
            }
            for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
                if (slot != LOGICAL_GLOVE && bindings.isGlove(inventory.getStackInSlot(slot))) {
                    return new Glove(selected, null, "an Aether glove is outside its native equipment position");
                }
            }
            return selected.isEmpty() ? Glove.EMPTY : new Glove(selected, null, null);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            return Glove.unavailable("the Aether glove selection could not be verified");
        }
    }

    static Glove selectedRing(ItemStack selected, ItemStack first, ItemStack second) {
        if (selected.isEmpty() || (selected == first) == (selected == second)) {
            return Glove.unavailable("the Aether glove could not be resolved to one physical classic ring");
        }
        return new Glove(selected, RING_KEYS[selected == first ? 0 : 1], null);
    }

    public static final class Glove {
        private static final Glove EMPTY = new Glove(ItemStack.EMPTY, null, null);

        public final ItemStack stack;
        public final String ringKey;
        public final String failure;

        private Glove(ItemStack stack, String ringKey, String failure) {
            this.stack = stack;
            this.ringKey = ringKey;
            this.failure = failure;
        }

        private static Glove unavailable(String failure) {
            return new Glove(ItemStack.EMPTY, null, failure);
        }
    }

    private static final class Bindings {
        private final Capability<?> aether;
        private final Class<?> inventoryClass;
        private final Method inventory;
        private final Class<?> accessory;
        private final Method accessoryType;
        private final Field gloveType;
        private final Capability<?> baubles;
        private final Object ring;

        private Bindings(boolean bridged) throws ReflectiveOperationException {
            aether = (Capability<?>) Class.forName(AETHER + "api.AetherAPI").getField("AETHER_PLAYER").get(null);
            inventory = Class.forName(AETHER + "api.player.IPlayerAether").getMethod("getAccessoryInventory");
            inventoryClass = Class.forName(AETHER + "containers.inventory.InventoryAccessories");
            accessory = Class.forName(AETHER + "items.accessories.ItemAccessory");
            accessoryType = accessory.getMethod("getType");
            if (aether == null) {
                throw new IllegalStateException("Aether player capability is missing");
            }
            if (bridged) {
                gloveType = Class.forName("henrykado.aetherbaubles.ABConfig").getField("glovesBaubleType");
                ring = gloveType.getType().getField("RING").get(null);
                baubles = (Capability<?>) Class.forName("baubles.api.cap.BaublesCapabilities")
                        .getField("CAPABILITY_BAUBLES").get(null);
                int[] slots = (int[]) gloveType.getType().getMethod("getValidSlots").invoke(ring);
                if (baubles == null || !Arrays.equals(slots, new int[]{1, 2})) {
                    throw new IllegalStateException("classic Baubles ring binding is missing");
                }
            } else {
                gloveType = null;
                ring = null;
                baubles = null;
            }
        }

        private boolean ringSetting() throws IllegalAccessException {
            return gloveType == null || gloveType.get(null) == ring;
        }

        private boolean isGlove(ItemStack stack) throws ReflectiveOperationException {
            return !stack.isEmpty() && accessory.isInstance(stack.getItem())
                    && "GLOVE".equals(((Enum<?>) accessoryType.invoke(stack.getItem())).name());
        }
    }
}
