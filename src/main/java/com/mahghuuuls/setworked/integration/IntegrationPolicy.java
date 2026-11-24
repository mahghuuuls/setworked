package com.mahghuuuls.setworked.integration;

public final class IntegrationPolicy {
    private final IntegrationMode mode;
    private final boolean sourceReady;
    private final boolean equipmentVerified;
    private final boolean authoredReplacement;

    public IntegrationPolicy(IntegrationMode mode, boolean sourceReady, boolean equipmentVerified,
                             boolean authoredReplacement) {
        this.mode = mode;
        this.sourceReady = sourceReady;
        this.equipmentVerified = equipmentVerified;
        this.authoredReplacement = authoredReplacement;
    }

    public IntegrationMode mode() {
        return mode;
    }

    public boolean canRemoveOriginal() {
        return mode != IntegrationMode.DISABLED && sourceReady && equipmentVerified;
    }

    public boolean sourceReady() {
        return sourceReady;
    }

    public boolean equipmentVerified() {
        return equipmentVerified;
    }

    public boolean authoredReplacement() {
        return authoredReplacement;
    }
}
