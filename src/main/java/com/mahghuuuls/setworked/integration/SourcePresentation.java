package com.mahghuuuls.setworked.integration;

import com.mahghuuuls.setworked.integration.wizardry.WizardrySource;

/** The source contribution that was qualified on the logical server. */
public enum SourcePresentation {
    UNAVAILABLE, STOCK, JAWMS_SAGE;

    public boolean appliesTo(IntegrationSet set) {
        return this != JAWMS_SAGE || WizardrySource.SAGE_SETS.contains(set);
    }
}
