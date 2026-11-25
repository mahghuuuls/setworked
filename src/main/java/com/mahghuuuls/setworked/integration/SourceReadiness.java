package com.mahghuuuls.setworked.integration;

/** Equipment trust is separate from whether the original effect can be mirrored. */
public final class SourceReadiness {
    public static final SourceReadiness ABSENT = new SourceReadiness(false, SourcePresentation.UNAVAILABLE, null);
    public static final SourceReadiness READY = new SourceReadiness(true, SourcePresentation.STOCK, null);
    public static final SourceReadiness JAWMS_SAGE = new SourceReadiness(true, SourcePresentation.JAWMS_SAGE, null);

    private final boolean verifiedEquipment;
    private final SourcePresentation presentation;
    private final String reason;

    private SourceReadiness(boolean verifiedEquipment, SourcePresentation presentation, String reason) {
        this.verifiedEquipment = verifiedEquipment;
        this.presentation = presentation;
        this.reason = reason;
    }

    public static SourceReadiness unavailable(boolean verifiedEquipment, String reason) {
        return new SourceReadiness(verifiedEquipment, SourcePresentation.UNAVAILABLE, reason);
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
}
