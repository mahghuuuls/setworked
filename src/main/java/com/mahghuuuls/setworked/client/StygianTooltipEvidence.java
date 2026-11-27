package com.mahghuuuls.setworked.client;

final class StygianTooltipEvidence {
    private static final String SOURCE_LINE = "\u00a7bFull set give Resistance III during the night.";

    private StygianTooltipEvidence() {
    }

    static OwnedTooltipLines owned(String line) {
        return SOURCE_LINE.equals(line) ? OwnedTooltipLines.withResidual(line, null) : null;
    }
}
