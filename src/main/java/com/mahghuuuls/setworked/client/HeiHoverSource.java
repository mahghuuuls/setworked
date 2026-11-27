package com.mahghuuuls.setworked.client;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;

import java.io.IOException;

public final class HeiHoverSource {
    private static final HashCode ARTIFACT = HashCode.fromString(
            "f61d5387728adfb36b07fd8426ce43d9e0f0926c9412f5740b2b0f3dbb587998");

    private HeiHoverSource() {
    }

    public static boolean isQualified() {
        return Admission.QUALIFIED;
    }

    private static final class Admission {
        private static final boolean QUALIFIED = verify();

        private static boolean verify() {
            ModContainer mod = Loader.instance().getIndexedModList().get("jei");
            if (mod == null || !"4.38.1".equals(mod.getVersion())) {
                return false;
            }
            try {
                return ARTIFACT.equals(Files.asByteSource(mod.getSource()).hash(Hashing.sha256()));
            } catch (IOException | RuntimeException failure) {
                return false;
            }
        }
    }
}
