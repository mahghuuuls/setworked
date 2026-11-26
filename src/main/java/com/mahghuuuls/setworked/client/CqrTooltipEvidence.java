package com.mahghuuuls.setworked.client;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.cqr.CqrSource;

import java.nio.charset.StandardCharsets;

final class CqrTooltipEvidence {
    // These fingerprints include the source color code and full English line from the pinned jar.
    private static final HashCode HINT = HashCode.fromString(
            "fd1ec858fd0ea7c2e4922b02a67fa17faf8a82945b7d81369cef5c4384ea6a3c");
    private static final HashCode SPIDER = HashCode.fromString(
            "2a06fea6bd7543bfc6f4a64a777a14e93a46be77fd9fc54990dee2f6e0f7d35b");
    private static final HashCode BULL = HashCode.fromString(
            "f5c3a9d11174b6a86ad477d68a281f909dd7dd53b4a3597d8debf175c6142849");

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
        HashCode expected = set == CqrSource.SPIDER ? SPIDER : BULL;
        if (!expected.equals(fingerprint)) {
            return null;
        }
        // For these exact lines the first sentence is flavor and the second is the full-set claim.
        return OwnedTooltipLines.withResidual(line, line.substring(0, line.indexOf(". ") + 1));
    }
}
