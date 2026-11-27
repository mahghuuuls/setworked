package com.mahghuuuls.setworked.integration;

import com.mahghuuuls.setworked.integration.dungeonadditions.DungeonAdditionsSource;
import com.mahghuuuls.setworked.integration.wizardry.WizardrySource;

import java.util.Collections;
import java.util.Set;

/** The source contribution that was qualified on the logical server. */
public enum SourcePresentation {
    UNAVAILABLE, STOCK, JAWMS_SAGE, JAWMS_ANCIENT_SAGE, ANCIENT_WARLOCK, FLAME_AMBITION_ONLY;

    public boolean isJawmsSage() {
        return this == JAWMS_SAGE || this == JAWMS_ANCIENT_SAGE;
    }

    public Set<String> applicableMirrors(IntegrationSet set) {
        switch (this) {
            case UNAVAILABLE:
                return Collections.emptySet();
            case FLAME_AMBITION_ONLY:
                return set == DungeonAdditionsSource.FLAME
                        ? Collections.singleton(DungeonAdditionsSource.FLAME_AMBITION_RANGE) : Collections.emptySet();
            default:
                return set.mirrors().keySet();
        }
    }

    public boolean appliesTo(IntegrationSet set) {
        switch (this) {
            case JAWMS_SAGE:
            case JAWMS_ANCIENT_SAGE:
                return WizardrySource.SAGE_SETS.contains(set);
            case ANCIENT_WARLOCK:
                return WizardrySource.WARLOCK_SETS.contains(set);
            case FLAME_AMBITION_ONLY:
                return set == DungeonAdditionsSource.FLAME;
            default:
                return true;
        }
    }
}
