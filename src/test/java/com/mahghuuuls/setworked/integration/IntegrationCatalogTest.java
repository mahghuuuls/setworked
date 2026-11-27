package com.mahghuuuls.setworked.integration;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IntegrationCatalogTest {
    private static final Pattern ID = Pattern.compile("`(setworked:[a-z0-9_]+)`");

    @Test
    void scriptingReferenceMatchesEveryRegisteredIntegrationAndMirror() throws IOException {
        Map<String, Set<String>> documented = new LinkedHashMap<>();
        for (String line : Files.readAllLines(Paths.get("SCRIPTING.md"), StandardCharsets.UTF_8)) {
            if (!line.startsWith("|")) {
                continue;
            }
            Matcher ids = ID.matcher(line);
            if (!ids.find()) {
                continue;
            }
            String set = ids.group(1);
            Set<String> mirrors = new HashSet<>();
            while (ids.find()) {
                assertTrue(mirrors.add(ids.group(1)), "Repeated mirror in " + set);
            }
            assertFalse(mirrors.isEmpty(), "No documented mirrors for " + set);
            assertNull(documented.put(set, mirrors), "Repeated set in the scripting reference: " + set);
        }

        Map<String, Set<String>> catalog = new LinkedHashMap<>();
        Set<String> uniqueMirrors = new HashSet<>();
        for (IntegrationSet set : IntegrationCatalog.ALL) {
            assertNull(catalog.put(set.setId(), set.mirrors().keySet()), "Repeated set in the catalog: " + set.setId());
            for (String mirror : set.mirrors().keySet()) {
                assertTrue(uniqueMirrors.add(mirror), "Mirror assigned to more than one set: " + mirror);
            }
        }
        assertFalse(documented.isEmpty());
        assertEquals(catalog, documented);
    }
}
