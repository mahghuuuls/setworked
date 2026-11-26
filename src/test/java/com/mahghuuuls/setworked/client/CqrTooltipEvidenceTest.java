package com.mahghuuuls.setworked.client;

import com.google.common.hash.Hashing;
import com.google.common.io.Files;
import com.mahghuuuls.setworked.integration.cqr.CqrSource;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import net.minecraft.util.text.TextFormatting;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CqrTooltipEvidenceTest {
    private static final String MIXED = "\u00a79Complete outfit effect. Independent protection.";
    private static final String RESIDUAL = "\u00a79Independent protection.";
    private static final String TIMER = "\u00a7cNative timer 0:17";

    @Test
    void keepsIndependentFormattingAndTheTimerInTheirOriginalPositions() {
        List<String> lines = new ArrayList<>(Arrays.asList(TIMER, MIXED, "Pack line"));
        assertTrue(OwnedTooltipLines.withResidual(MIXED, RESIDUAL).remove(lines));
        assertEquals(Arrays.asList(TIMER, RESIDUAL, "Pack line"), lines);
    }

    @Test
    void rejectsLookalikesWithoutExactSourceEvidence() {
        assertNull(CqrTooltipEvidence.owned(CqrSource.TURTLE, MIXED));
        assertNull(CqrTooltipEvidence.owned(CqrSource.SLIME, "\u00a79Maximum health, and a full outfit reaction."));
        assertNull(CqrTooltipEvidence.owned(CqrSource.TURTLE, TIMER));
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "SETWORKED_CQR_TEST_JAR", matches = ".+")
    void recognizesBothExactReleasedFragmentsAndKeepsTheirIndependentText() throws IOException {
        File jar = new File(System.getenv("SETWORKED_CQR_TEST_JAR"));
        assertEquals("5b924094259574e291499a6416f4f4d12baeb264abac4c15b599155cc78ba9ea",
                Files.asByteSource(jar).hash(Hashing.sha256()).toString());
        Properties locale = new Properties();
        try (ZipFile archive = new ZipFile(jar);
             Reader input = new InputStreamReader(
                     archive.getInputStream(archive.getEntry("assets/cqrepoured/lang/en_us.lang")),
                     StandardCharsets.UTF_8)) {
            locale.load(input);
        }
        assertNativeResidual(locale, CqrSource.SLIME, "slime",
                "05404c91ada95743afa3f74491b741ea6e8a90a0d96d0ca2ec94656cd8514124");
        assertNativeResidual(locale, CqrSource.TURTLE, "turtle",
                "1e4320ed18a8a7f522b9de978854f13911bcc5a2acb09670adaf9fb06f0fdca5");
    }

    private static void assertNativeResidual(Properties locale, IntegrationSet set, String family, String expected) {
        String nativeText = locale.getProperty("description." + family + "_armor.name");
        assertNotNull(nativeText);
        String line = TextFormatting.BLUE + nativeText;
        OwnedTooltipLines owned = CqrTooltipEvidence.owned(set, line);
        assertNotNull(owned);
        List<String> lines = new ArrayList<>(Arrays.asList(TIMER, line, "Other lore"));
        assertTrue(owned.remove(lines));
        assertEquals(3, lines.size());
        assertEquals(TIMER, lines.get(0));
        assertEquals(expected, Hashing.sha256().hashString(lines.get(1), StandardCharsets.UTF_8).toString());
        assertEquals("Other lore", lines.get(2));
    }

    @Test
    void cannotRemoveAMissingDuplicateOrForeignCopy() {
        OwnedTooltipLines owned = OwnedTooltipLines.withResidual(MIXED, RESIDUAL);
        for (List<String> source : Arrays.asList(Arrays.asList(TIMER, MIXED, new String(MIXED)),
                Arrays.asList(TIMER, new String(MIXED)), Arrays.asList(TIMER, "Other lore"))) {
            List<String> lines = new ArrayList<>(source);
            assertFalse(owned.remove(lines));
            assertEquals(source, lines);
        }
    }
}
