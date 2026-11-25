package com.mahghuuuls.setworked.integration.wizardry;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;

import java.io.IOException;

/** Pinned identity for the optional generated Sage layer. */
public final class JawmsSource {
    public static final String MOD_ID = "jawms";
    public static final String RULES_MESSAGE = "com.mahghuuuls.jawms.internal.rules.GameplayRulesMessage";
    public static final String RULES_HANDLER = RULES_MESSAGE + "$Handler";
    public static final String TOOLTIP_HANDLER = "com.mahghuuuls.jawms.client.ManaItemTooltipHandler";
    private static final HashCode QUALIFIED_ARTIFACT = HashCode.fromString(
            "6b4a5ee13e40f9c44bebd0ac25533087d6e80f106bfd936ea1ca379f98047dde");

    private JawmsSource() {
    }

    public static boolean isQualified() {
        ModContainer mod = Loader.instance().getIndexedModList().get(MOD_ID);
        if (mod == null || !"1.5.0".equals(mod.getVersion())) {
            return false;
        }
        try {
            return QUALIFIED_ARTIFACT.equals(Files.asByteSource(mod.getSource()).hash(Hashing.sha256()));
        } catch (IOException | SecurityException failure) {
            return false;
        }
    }
}
