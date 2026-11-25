package com.mahghuuuls.setworked;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SourceImportTest {
    private static final Pattern IMPORT = Pattern.compile("^\\s*import\\s+(?:static\\s+)?([^;]+);");

    @Test
    void keepsClientAndOptionalClassesOutOfCommonCode() throws IOException {
        Path source = Paths.get("src/main/java/com/mahghuuuls/setworked");
        List<Path> files;
        try (Stream<Path> paths = Files.walk(source)) {
            files = paths.filter(path -> path.toString().endsWith(".java")).collect(Collectors.toList());
        }
        List<String> invalid = new ArrayList<>();
        for (Path file : files) {
            String path = source.relativize(file).toString().replace('\\', '/');
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                Matcher matcher = IMPORT.matcher(line);
                if (matcher.find() && !allowedImport(path, matcher.group(1))) {
                    invalid.add(path + ": " + matcher.group(1));
                }
            }
        }
        assertTrue(invalid.isEmpty(), () -> "Imports across a side or provider boundary: " + invalid);
    }

    private static boolean allowedImport(String path, String name) {
        if (name.startsWith("com.mahghuuuls.setworks.core.")) {
            return path.startsWith("compat/setworks/");
        }
        if (name.startsWith("electroblob.wizardry.")) {
            return path.startsWith("integration/wizardry/") || path.equals("mixin/client/WizardryTooltipMixin.java");
        }
        if (name.startsWith("drzhark.mocreatures.")) {
            return path.startsWith("integration/mocreatures/") || path.equals("mixin/client/MoCreaturesTooltipMixin.java");
        }
        if (name.startsWith("com.mahghuuuls.jawms.")) {
            return path.startsWith("client/wizardry/") || path.startsWith("integration/wizardry/");
        }
        if (name.startsWith("net.minecraft.client.") || name.startsWith("net.minecraftforge.client.")
                || name.startsWith("com.mahghuuuls.setworks.client.")
                || name.startsWith("com.mahghuuuls.setworked.client.")
                || name.startsWith("com.mahghuuuls.setworked.mixin.client.")) {
            return path.startsWith("client/") || path.startsWith("mixin/client/");
        }
        return true;
    }
}
