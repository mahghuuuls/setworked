package com.mahghuuuls.setworked.integration;

/** Equipment trust is separate from whether the original effect can be mirrored. */
public final class SourceReadiness {
    public static final SourceReadiness ABSENT = new SourceReadiness(false, SourcePresentation.UNAVAILABLE, null);
    public static final SourceReadiness READY = new SourceReadiness(true, SourcePresentation.STOCK, null);
    public static final SourceReadiness JAWMS_SAGE = new SourceReadiness(true, SourcePresentation.JAWMS_SAGE, null);

    public static final SourceReadiness JAWMS_ANCIENT_SAGE = new SourceReadiness(true, SourcePresentation.JAWMS_ANCIENT_SAGE, null);

    public static final SourceReadiness FLAME_AMBITION_ONLY =
            new SourceReadiness(true, SourcePresentation.FLAME_AMBITION_ONLY, null);

    private final boolean verifiedEquipment;
    private final SourcePresentation presentation;
    private final String reason;
    private final float warlockPotency;

    private SourceReadiness(boolean verifiedEquipment, SourcePresentation presentation, String reason) {
        this(verifiedEquipment, presentation, reason, 0);
    }

    private SourceReadiness(boolean verifiedEquipment, SourcePresentation presentation, String reason,
                            float warlockPotency) {
        this.verifiedEquipment = verifiedEquipment;
        this.presentation = presentation;
        this.reason = reason;
        this.warlockPotency = warlockPotency;
    }

    public static SourceReadiness unavailable(boolean verifiedEquipment, String reason) {
        return new SourceReadiness(verifiedEquipment, SourcePresentation.UNAVAILABLE, reason);
    }

    public static SourceReadiness warlockPotency(float potency) {
        return new SourceReadiness(true, SourcePresentation.ANCIENT_WARLOCK, null, potency);
    }

    public boolean hasVerifiedEquipment() {
        return verifiedEquipment;
    }

    public String reason() {
        return reason;
    }

    public SourcePresentation presentation() {
        return presentation;
    }

    public float warlockPotency() {
        return warlockPotency;
    }
}
