package com.mahghuuuls.setworked.client;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.cqr.CqrSource;
import net.minecraft.util.text.TextFormatting;

import java.nio.charset.StandardCharsets;

final class CqrTooltipEvidence {
    // These fingerprints include the source color code and full English line from the pinned jar.
    private static final HashCode HINT = HashCode.fromString(
            "fd1ec858fd0ea7c2e4922b02a67fa17faf8a82945b7d81369cef5c4384ea6a3c");
    private static final HashCode SPIDER = HashCode.fromString(
            "2a06fea6bd7543bfc6f4a64a777a14e93a46be77fd9fc54990dee2f6e0f7d35b");
    private static final HashCode BULL = HashCode.fromString(
            "f5c3a9d11174b6a86ad477d68a281f909dd7dd53b4a3597d8debf175c6142849");
    private static final HashCode SLIME = HashCode.fromString(
            "33ece5034cf641ab3b690a266732f9d8bce8c75dedfc0efa5dd767d7a960323a");
    private static final HashCode TURTLE = HashCode.fromString(
            "75f39229845cb38b05236b6bd61fb77f2e5896b361572562de66b4c32175baa8");

    private CqrTooltipEvidence() {
    }

    static OwnedTooltipLines owned(IntegrationSet set, String line) {
        if (line == null) {
            return null;
        }
        HashCode fingerprint = Hashing.sha256().hashString(line, StandardCharsets.UTF_8);
        if (HINT.equals(fingerprint)) {
            return OwnedTooltipLines.withResidual(line, line);
        }
        if ((set == CqrSource.SPIDER && SPIDER.equals(fingerprint)) || (set == CqrSource.BULL && BULL.equals(fingerprint))) {
            return OwnedTooltipLines.withResidual(line, line.substring(0, line.indexOf(". ") + 1));
        }
        if (set == CqrSource.SLIME && SLIME.equals(fingerprint)) {
            // Keep the independent health clause as a blue sentence.
            String health = line.substring(line.indexOf(", ") + 2, line.indexOf(", and "));
            String sentence = Character.toUpperCase(health.charAt(0)) + health.substring(1) + ".";
            return OwnedTooltipLines.withResidual(line, TextFormatting.BLUE + sentence);
        }
        if (set == CqrSource.TURTLE && TURTLE.equals(fingerprint)) {
            return OwnedTooltipLines.withResidual(line, TextFormatting.BLUE + line.substring(line.indexOf(". ") + 2));
        }
        return null;
    }
}
