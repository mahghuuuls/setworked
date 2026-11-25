package com.mahghuuuls.setworked.integration;

/** Equipment trust is separate from whether the original effect can be mirrored. */
public final class SourceReadiness {
    public static final SourceReadiness ABSENT = new SourceReadiness(false, null);
    public static final SourceReadiness READY = new SourceReadiness(true, null);

    private final boolean verifiedEquipment;
    private final String reason;

    private SourceReadiness(boolean verifiedEquipment, String reason) {
        this.verifiedEquipment = verifiedEquipment;
        this.reason = reason;
    }

    public static SourceReadiness unavailable(boolean verifiedEquipment, String reason) {
        return new SourceReadiness(verifiedEquipment, reason);
    }

    public boolean hasVerifiedEquipment() {
        return verifiedEquipment;
    }

    public String reason() {
        return reason;
    }
}
