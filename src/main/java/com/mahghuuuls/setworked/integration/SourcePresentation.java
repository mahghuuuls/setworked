package com.mahghuuuls.setworked.integration;

import com.mahghuuuls.setworked.integration.wizardry.WizardrySource;

/** The source contribution that was qualified on the logical server. */
public enum SourcePresentation {
    UNAVAILABLE, STOCK, JAWMS_SAGE, ANCIENT_WARLOCK;

    public boolean appliesTo(IntegrationSet set) {
        switch (this) {
            case JAWMS_SAGE:
                return WizardrySource.SAGE_SETS.contains(set);
            case ANCIENT_WARLOCK:
                return WizardrySource.WARLOCK_SETS.contains(set);
            default:
                return true;
        }
    }
}
