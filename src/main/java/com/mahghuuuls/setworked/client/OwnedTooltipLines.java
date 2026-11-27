package com.mahghuuuls.setworked.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class OwnedTooltipLines {
    private final List<String> expected;
    private final int activeJewels;
    private final String residual;

    OwnedTooltipLines(String heading, String bonus) {
        this(Arrays.asList(heading, bonus), -1);
    }

    OwnedTooltipLines(List<String> expected, int activeJewels) {
        this(expected, activeJewels, null);
    }

    private OwnedTooltipLines(List<String> expected, int activeJewels, String residual) {
        this.expected = new ArrayList<>(expected);
        this.activeJewels = activeJewels;
        this.residual = residual;
    }

    static OwnedTooltipLines withResidual(String original, String residual) {
        return new OwnedTooltipLines(Collections.singletonList(original), -1, residual);
    }

    int activeJewels() {
        return activeJewels;
    }

    int uniqueIndex(List<String> lines) {
        int owned = -1;
        int matching = 0;
        int length = expected.size();
        for (int index = 0; index + length <= lines.size(); index++) {
            List<String> candidate = lines.subList(index, index + length);
            if (!expected.equals(candidate)) {
                continue;
            }
            matching++;
            boolean sameReferences = true;
            for (int offset = 0; offset < length; offset++) {
                if (expected.get(offset) != candidate.get(offset)) {
                    sameReferences = false;
                    break;
                }
            }
            if (sameReferences) {
                owned = index;
            }
        }
        return matching == 1 ? owned : -1;
    }

    boolean remove(List<String> lines) {
        int owned = uniqueIndex(lines);
        if (owned < 0) {
            return false;
        }
        int length = expected.size();
        if (residual == null) {
            lines.subList(owned, owned + length).clear();
        } else if (residual != expected.get(0)) {
            lines.set(owned, residual);
        }
        return true;
    }
}
