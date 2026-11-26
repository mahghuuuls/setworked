package com.mahghuuuls.setworked.integration.wizardry;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.SourceReadiness;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Provider admission and distinct Ancient Spellcraft accessory reads for Jewels of Power. */
public final class JewelsSource {
    public static final String MOD_ID = AncientSpellcraftSource.MOD_ID;
    public static final String ITEM_CLASS = "com.windanesz.ancientspellcraft.item.ItemSetArtefact";
    public static final String RING = MOD_ID + ":ring_power";
    public static final String AMULET = MOD_ID + ":amulet_power";
    public static final String ORB = MOD_ID + ":charm_power_orb";
    public static final IntegrationSet SET = new IntegrationSet(MOD_ID, "setworked:ancientspellcraft_jewels_of_power",
            "setworked:ancientspellcraft_jewels_of_power_potency", "setworked.ancientspellcraft_jewels_of_power.potency",
            2, "ring_power", "amulet_power", "charm_power_orb");

    private static final String ANCIENT = "com.windanesz.ancientspellcraft.";
    private static final String WIZARDRY = "electroblob.wizardry.";
    private static final ResourceLocation HOOK_BELT = new ResourceLocation(MOD_ID, "belt_hook");
    private static final HashCode CLASSIC_BAUBLES = HashCode.fromString(
            "b32010b2f2778aa1188585e7ead91ad46d4cb2c715f9c778a61848ba7fe51f8d");

    private final SourceReadiness readiness;
    private final Settings settings;
    private final Locations locations;
    private volatile String settingsFailure;

    private JewelsSource(SourceReadiness readiness, Settings settings, Locations locations) {
        this.readiness = readiness;
        this.settings = settings;
        this.locations = locations;
    }

    public static JewelsSource open() {
        ModContainer ancient = Loader.instance().getIndexedModList().get(MOD_ID);
        if (ancient == null) {
            return new JewelsSource(SourceReadiness.ABSENT, null, null);
        }

        try {
            String providerFailure = providerFailure(Loader.instance().getIndexedModList().get("baubles"));
            if (providerFailure != null) {
                return unavailable(providerFailure);
            }
            if (!AncientSpellcraftSource.matchesArtifact(ancient) || WizardrySource.verifyArtifact() != SourceReadiness.READY) {
                return unavailable("the installed Ancient Spellcraft and Wizardry combination is not qualified for Jewels");
            }
            Settings settings = new Settings();
            String failure = settings.failure();
            if (failure != null) {
                return unavailable(failure);
            }
            return new JewelsSource(SourceReadiness.READY, settings, new Locations());
        } catch (IOException | ReflectiveOperationException | LinkageError | RuntimeException failure) {
            return unavailable("Jewels accessory rules could not be verified");
        }
    }

    public static boolean clientProfileSupported() {
        try {
            ModContainer ancient = Loader.instance().getIndexedModList().get(MOD_ID);
            return ancient != null && providerFailure(Loader.instance().getIndexedModList().get("baubles")) == null
                    && AncientSpellcraftSource.matchesArtifact(ancient)
                    && WizardrySource.verifyArtifact() == SourceReadiness.READY;
        } catch (IOException | RuntimeException failure) {
            return false;
        }
    }

    static String providerFailure(ModContainer provider) throws IOException {
        if (provider == null) {
            return "classic Baubles is required for this Jewels integration";
        }
        if ("1.5.2".equals(provider.getVersion()) && supportsProvider(provider.getVersion(),
                Files.asByteSource(provider.getSource()).hash(Hashing.sha256()))) {
            return null;
        }
        return "accessory provider " + provider.getName() + " " + provider.getVersion()
                + " is not qualified for Jewels of Power; use verified classic Baubles";
    }

    static boolean supportsProvider(String version, HashCode hash) {
        return "1.5.2".equals(version) && CLASSIC_BAUBLES.equals(hash);
    }

    private static JewelsSource unavailable(String reason) {
        return new JewelsSource(SourceReadiness.unavailable(false, reason), null, null);
    }

    public SourceReadiness readiness() {
        return readiness;
    }

    public void refreshSettings() {
        try {
            settingsFailure = settings.failure();
        } catch (ReflectiveOperationException | LinkageError | RuntimeException failure) {
            settingsFailure = "live Jewels settings could not be verified";
        }
    }

    public boolean settingsAvailable() {
        return settingsFailure == null;
    }

    public Accessories readAccessories(EntityPlayer player) {
        String failure = settingsFailure;
        return accessories(readHook(player), readStored(player), failure);
    }

    static Accessories accessories(ItemStack hook, ItemStack stored, String failure) {
        if (failure == null && (hook == null || stored == null)) {
            failure = "the current Jewels locations could not be read";
        }
        return new Accessories(hook == null ? ItemStack.EMPTY : hook, stored == null ? ItemStack.EMPTY : stored, failure);
    }

    private ItemStack readHook(EntityPlayer player) {
        try {
            Object handler = player.getCapability(locations.baubles, null);
            if (handler != null) {
                ItemStack belt = (ItemStack) locations.baubleStack.invoke(handler, 3);
                return HOOK_BELT.equals(belt.getItem().getRegistryName())
                        ? (ItemStack) locations.beltItem.invoke(null, belt, 0) : ItemStack.EMPTY;
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException unavailable) {
            // A failed read is distinct from a known empty accessory slot.
        }
        return null;
    }

    private ItemStack readStored(EntityPlayer player) {
        try {
            Object data = locations.wizardData.invoke(null, player);
            if (data != null) {
                Optional<?> item = (Optional<?>) locations.storedArtefact.invoke(null, data);
                boolean storedActive = item.isPresent() && (Boolean.TRUE.equals(locations.attuned.invoke(null, player))
                        || Boolean.TRUE.equals(locations.fullWarlock.invoke(null, player, null, locations.warlock)));
                return storedActive ? new ItemStack((Item) item.get()) : ItemStack.EMPTY;
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException unavailable) {
            // Preserve the independent belt read if WizardData is not available.
        }
        return null;
    }

    public static int potencyPoints(int activeJewels) {
        return 5 * (activeJewels - 1);
    }

    public static final class Accessories {
        public final ItemStack hook;
        public final ItemStack stored;
        public final String failure;

        private Accessories(ItemStack hook, ItemStack stored, String failure) {
            this.hook = hook;
            this.stored = stored;
            this.failure = failure;
        }
    }

    private static final class Settings {
        private final Method wizardryEnabled;
        private final Method ancientEnabled;
        private final Method itemEnabled;
        private final Map<ResourceLocation, Item> items = new LinkedHashMap<>();

        Settings() throws ReflectiveOperationException {
            wizardryEnabled = Class.forName(WIZARDRY + "integration.baubles.WizardryBaublesIntegration").getMethod("enabled");
            ancientEnabled = Class.forName(ANCIENT + "integration.baubles.ASBaublesIntegration").getMethod("enabled");
            Class<?> setItem = Class.forName(ITEM_CLASS);
            itemEnabled = setItem.getMethod("isEnabled");
            for (ResourceLocation id : SET.itemIds()) {
                Item item = ForgeRegistries.ITEMS.getValue(id);
                items.put(id, setItem.isInstance(item) ? item : null);
            }
        }

        String failure() throws ReflectiveOperationException {
            if (!Boolean.TRUE.equals(wizardryEnabled.invoke(null)) || !Boolean.TRUE.equals(ancientEnabled.invoke(null))) {
                return "Wizardry and Ancient Spellcraft Baubles integration must both be enabled";
            }
            for (Map.Entry<ResourceLocation, Item> entry : items.entrySet()) {
                if (entry.getValue() == null || !Boolean.TRUE.equals(itemEnabled.invoke(entry.getValue()))) {
                    return "source eligibility for " + entry.getKey() + " could not be verified";
                }
            }
            return null;
        }
    }

    private static final class Locations {
        private final Capability<?> baubles;
        private final Method baubleStack;
        private final Method beltItem;
        private final Method wizardData;
        private final Method storedArtefact;
        private final Method attuned;
        private final Method fullWarlock;
        private final Object warlock;

        private Locations() throws ReflectiveOperationException {
            baubles = (Capability<?>) Class.forName("baubles.api.cap.BaublesCapabilities")
                    .getField("CAPABILITY_BAUBLES").get(null);
            if (baubles == null) {
                throw new ReflectiveOperationException("Baubles capability is unavailable");
            }
            baubleStack = Class.forName("baubles.api.cap.IBaublesItemHandler").getMethod("getStackInSlot", int.class);
            beltItem = Class.forName(ANCIENT + "item.AbstractItemArtefactWithSlots")
                    .getMethod("getItemForSlot", ItemStack.class, int.class);
            Class<?> dataClass = Class.forName(WIZARDRY + "data.WizardData");
            wizardData = dataClass.getMethod("get", EntityPlayer.class);
            storedArtefact = Class.forName(ANCIENT + "spell.AbsorbArtefact").getMethod("getArtefact", dataClass);
            attuned = Class.forName(ANCIENT + "ritual.WarlockAttunement")
                    .getMethod("isWarlockAttuned", EntityPlayer.class);
            Class<?> armourClass = Class.forName(WIZARDRY + "item.ItemWizardArmour$ArmourClass");
            Class<?> elementClass = Class.forName(WIZARDRY + "constants.Element");
            fullWarlock = Class.forName(ANCIENT + "util.WizardArmourUtils")
                    .getMethod("isWearingFullSet", EntityLivingBase.class, elementClass, armourClass);
            warlock = armourClass.getField("WARLOCK").get(null);
        }
    }
}
