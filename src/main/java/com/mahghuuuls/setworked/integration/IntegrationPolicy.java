package com.mahghuuuls.setworked.integration;

public final class IntegrationPolicy {
    private final IntegrationMode mode;
    private final SourcePresentation presentation;
    private final boolean equipmentVerified;
    private final int authoredMirrors;
    private final float warlockPotency;

    public IntegrationPolicy(IntegrationMode mode, SourcePresentation presentation, boolean equipmentVerified,
                             boolean authoredReplacement) {
        this(mode, presentation, equipmentVerified, authoredReplacement, 0);
    }

    public IntegrationPolicy(IntegrationMode mode, SourcePresentation presentation, boolean equipmentVerified,
                             boolean authoredReplacement, float warlockPotency) {
        this(mode, presentation, equipmentVerified, authoredReplacement ? 1 : 0, warlockPotency);
    }

    public IntegrationPolicy(IntegrationMode mode, SourcePresentation presentation, boolean equipmentVerified,
                             int authoredMirrors, float warlockPotency) {
        this.mode = mode;
        this.presentation = presentation;
        this.equipmentVerified = equipmentVerified;
        this.authoredMirrors = authoredMirrors;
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
        return authoredMirrors != 0;
    }

    public int authoredMirrors() {
        return authoredMirrors;
    }

    public boolean authoredMirror(IntegrationSet set, String bonusId) {
        int index = 0;
        for (String id : set.mirrors().keySet()) {
            if (id.equals(bonusId)) {
                return (authoredMirrors & (1 << index)) != 0;
            }
            index++;
        }
        return false;
    }

    public float warlockPotency() {
        return warlockPotency;
    }
}
