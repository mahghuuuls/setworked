package com.mahghuuuls.setworked.integration;

import com.mahghuuuls.setworked.integration.mocreatures.ScorpionSet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public final class SkipLog {
    private static final Logger LOGGER = LogManager.getLogger("Setworked");
    private final Map<ScorpionSet, String> reasons = new HashMap<>();

    public void skip(ScorpionSet set, String reason) {
        if (!reason.equals(reasons.put(set, reason))) {
            LOGGER.warn("Skipped {} integration {}: {}", ScorpionSet.SOURCE, set.setId(), reason);
        }
    }

    public void recovered(ScorpionSet set) {
        reasons.remove(set);
    }

    public void clear() {
        reasons.clear();
    }
}
