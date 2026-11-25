package com.mahghuuuls.setworked.integration;

public final class IntegrationPolicy {
    private final IntegrationMode mode;
    private final SourcePresentation presentation;
    private final boolean equipmentVerified;
    private final boolean authoredReplacement;
    private final float warlockPotency;

    public IntegrationPolicy(IntegrationMode mode, SourcePresentation presentation, boolean equipmentVerified,
                             boolean authoredReplacement) {
        this(mode, presentation, equipmentVerified, authoredReplacement, 0);
    }

    public IntegrationPolicy(IntegrationMode mode, SourcePresentation presentation, boolean equipmentVerified,
                             boolean authoredReplacement, float warlockPotency) {
        this.mode = mode;
        this.presentation = presentation;
        this.equipmentVerified = equipmentVerified;
        this.authoredReplacement = authoredReplacement;
        this.warlockPotency = warlockPotency;
    }

    public IntegrationMode mode() {
        return mode;
    }

    public boolean canRemoveOriginal() {
        return mode != IntegrationMode.DISABLED && presentation != SourcePresentation.UNAVAILABLE && equipmentVerified;
    }

    public SourcePresentation presentation() {
        return presentation;
    }

    public boolean equipmentVerified() {
        return equipmentVerified;
    }

    public boolean authoredReplacement() {
        return authoredReplacement;
    }

    public float warlockPotency() {
        return warlockPotency;
    }
}
