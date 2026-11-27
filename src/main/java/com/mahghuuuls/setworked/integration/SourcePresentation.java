package com.mahghuuuls.setworked.integration;

import com.mahghuuuls.setworked.integration.wizardry.WizardrySource;

/** The source contribution that was qualified on the logical server. */
public enum SourcePresentation {
    UNAVAILABLE, STOCK, JAWMS_SAGE, JAWMS_ANCIENT_SAGE, ANCIENT_WARLOCK;

    public boolean isJawmsSage() {
        return this == JAWMS_SAGE || this == JAWMS_ANCIENT_SAGE;
    }

    public boolean appliesTo(IntegrationSet set) {
        switch (this) {
            case JAWMS_SAGE:
            case JAWMS_ANCIENT_SAGE:
                return WizardrySource.SAGE_SETS.contains(set);
            case ANCIENT_WARLOCK:
                return WizardrySource.WARLOCK_SETS.contains(set);
            default:
                return true;
        }
    }
}
