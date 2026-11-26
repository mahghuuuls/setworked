package com.mahghuuuls.setworked.integration.wizardry;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.mahghuuuls.setworked.integration.SourceReadiness;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;

import java.io.IOException;
import java.lang.reflect.Field;

/** Reads the live settings used by the pinned Warlock spell modifier. */
final class AncientSpellcraftSource {
    static final String MOD_ID = "ancientspellcraft";
    private static final HashCode QUALIFIED_ARTIFACT = HashCode.fromString(
            "a47647ad039d1cbfee94059c508800c4fa956b9a26b570b20c94c48a3961c215");

    private AncientSpellcraftSource() {
    }

    static SourceReadiness warlockProfile() {
        ModContainer mod = Loader.instance().getIndexedModList().get(MOD_ID);
        if (mod == null) {
            return SourceReadiness.READY;
        }
        try {
            if (!matchesArtifact(mod)) {
                return SourceReadiness.unavailable(true, "the installed Ancient Spellcraft artifact is not qualified for Warlock");
            }
            Class<?> settings = Class.forName("com.windanesz.ancientspellcraft.Settings");
            Field generalField = settings.getField("generalSettings");
            Object general = generalField.get(null);
            if (general != null) {
                Class<?> type = generalField.getType();
                if (!type.getField("warlock_bonus_override").getBoolean(general)) {
                    return SourceReadiness.READY;
                }
                float potency = type.getField("warlock_bonus_potency_amount").getFloat(general);
                if (Float.isFinite(potency)) {
                    return SourceReadiness.warlockPotency(potency);
                }
            }
        } catch (IOException | ReflectiveOperationException | LinkageError | SecurityException failure) {
            return SourceReadiness.unavailable(true, "the effective Ancient Spellcraft Warlock settings could not be verified");
        }
        return SourceReadiness.unavailable(true, "the effective Ancient Spellcraft Warlock settings are invalid");
    }

    static boolean matchesArtifact(ModContainer mod) throws IOException {
        return QUALIFIED_ARTIFACT.equals(Files.asByteSource(mod.getSource()).hash(Hashing.sha256()));
    }
}
