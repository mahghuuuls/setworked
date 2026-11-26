package com.mahghuuuls.setworked.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

final class OwnedTooltipLines {
    private final List<String> expected;
    private final int activeJewels;

    OwnedTooltipLines(String heading, String bonus) {
        this(Arrays.asList(heading, bonus), -1);
    }

    OwnedTooltipLines(List<String> expected, int activeJewels) {
        this.expected = new ArrayList<>(expected);
        this.activeJewels = activeJewels;
    }

    int activeJewels() {
        return activeJewels;
    }

    boolean remove(List<String> lines) {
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
        if (owned < 0 || matching != 1) {
            return false;
        }
        lines.subList(owned, owned + length).clear();
        return true;
    }
}
