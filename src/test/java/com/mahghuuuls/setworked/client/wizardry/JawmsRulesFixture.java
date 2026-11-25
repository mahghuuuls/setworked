package com.mahghuuuls.setworked.client.wizardry;

import java.util.Collections;

/** Creates provider snapshots without loading the optional mod in the unit suite. */
public final class JawmsRulesFixture {
    private JawmsRulesFixture() {
    }

    public static JawmsDisplayRules revision(long revision) {
        return revision(revision, 20);
    }

    public static JawmsDisplayRules revision(long revision, double points) {
        return new JawmsDisplayRules(revision, true, points, Collections.emptySet(), Collections.emptyMap());
    }
}
