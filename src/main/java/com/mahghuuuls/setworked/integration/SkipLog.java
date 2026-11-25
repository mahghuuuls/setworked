package com.mahghuuuls.setworked.integration;

import com.mahghuuuls.setworked.integration.mocreatures.ScorpionSet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class SkipLog {
    private static final Logger LOGGER = LogManager.getLogger("Setworked");
    private final Map<ScorpionSet, Set<String>> reported = new HashMap<>();

    public void skip(ScorpionSet set, String reason) {
        if (reported.computeIfAbsent(set, ignored -> new HashSet<>()).add(reason)) {
            LOGGER.warn("Skipped {} integration {}: {}", ScorpionSet.SOURCE, set.setId(), reason);
        }
    }

    public void clear() {
        reported.clear();
    }
}
