package com.mahghuuuls.setworked.integration.wizardry;

import com.google.common.hash.HashCode;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.ModContainer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JewelsSourceTest {
    @Test
    void sharingTheBaublesModIdDoesNotQualifyBubblesOrAnUnknownBuild() {
        HashCode classic = HashCode.fromString("b32010b2f2778aa1188585e7ead91ad46d4cb2c715f9c778a61848ba7fe51f8d");
        HashCode bubbles = HashCode.fromString("8a54cb9abafb14ce66bbc61fbfe5846fdeb3a4cf6ca6ff3bbd6bfe7b16f595f2");
        assertTrue(JewelsSource.supportsProvider("1.5.2", classic));
        assertFalse(JewelsSource.supportsProvider("2.4.10", bubbles));
        assertFalse(JewelsSource.supportsProvider("1.5.2", bubbles));
        assertFalse(JewelsSource.supportsProvider("2.4.9", classic));
    }

    @Test
    void providerAdmissionRejectsAbsentUnqualifiedAndUnreadableArchives(@TempDir Path directory) throws IOException {
        File unknown = Files.createFile(directory.resolve("unknown.jar")).toFile();
        assertTrue(JewelsSource.providerFailure(null).contains("classic Baubles is required"));
        assertTrue(JewelsSource.providerFailure(provider("Bubbles", "2.4.10", unknown)).contains("Bubbles 2.4.10"));
        assertTrue(JewelsSource.providerFailure(provider("Baubles", "1.5.2", unknown)).contains("not qualified"));
        assertThrows(IOException.class,
                () -> JewelsSource.providerFailure(provider("Baubles", "1.5.2", directory.resolve("missing.jar").toFile())));
    }

    @Test
    void unavailableBuiltInRetainsKnownIndependentAccessories() {
        Bootstrap.register();
        ItemStack belt = new ItemStack(Items.STICK);
        JewelsSource.Accessories disabled = JewelsSource.accessories(belt, ItemStack.EMPTY, "Ring disabled");
        assertSame(belt, disabled.hook);
        assertEquals("Ring disabled", disabled.failure);
        JewelsSource.Accessories unreadable = JewelsSource.accessories(belt, null, null);
        assertSame(belt, unreadable.hook);
        assertEquals("the current Jewels locations could not be read", unreadable.failure);
        assertNull(JewelsSource.accessories(belt, ItemStack.EMPTY, null).failure);
    }

    private static ModContainer provider(String name, String version, File archive) {
        return (ModContainer) Proxy.newProxyInstance(ModContainer.class.getClassLoader(),
                new Class<?>[]{ModContainer.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getName": return name;
                        case "getVersion": return version;
                        case "getSource": return archive;
                        default: throw new UnsupportedOperationException(method.getName());
                    }
                });
    }
}
