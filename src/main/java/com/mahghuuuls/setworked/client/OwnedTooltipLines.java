package com.mahghuuuls.setworked.client;

import java.util.List;

final class OwnedTooltipLines {
    private final String heading;
    private final String bonus;

    OwnedTooltipLines(String heading, String bonus) {
        this.heading = heading;
        this.bonus = bonus;
    }

    boolean remove(List<String> lines) {
        int owned = -1;
        int matching = 0;
        for (int index = 0; index + 1 < lines.size(); index++) {
            String first = lines.get(index);
            String second = lines.get(index + 1);
            if (heading.equals(first) && bonus.equals(second)) {
                matching++;
                if (first == heading && second == bonus) {
                    owned = index;
                }
            }
        }
        if (owned < 0 || matching != 1) {
            return false;
        }
        lines.subList(owned, owned + 2).clear();
        return true;
    }
}
