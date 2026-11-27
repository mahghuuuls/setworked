package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.integration.IntegrationCatalog;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import com.mahghuuuls.setworked.integration.cqr.CqrSource;
import com.mahghuuuls.setworked.integration.dungeonadditions.DungeonAdditionsSource;
import com.mahghuuuls.setworked.integration.endexpansion.EndExpansionSource;
import com.mahghuuuls.setworked.integration.stygian.StygianSource;
import net.minecraft.item.ItemStack;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class SourceCapture {
    private static final ThreadLocal<Capture> CURRENT = new ThreadLocal<>();

    private SourceCapture() {
    }

    public static void begin(ItemStack stack, List<String> lines, Object sourceItem, String source) {
        CURRENT.remove();
        IntegrationSet set = IntegrationCatalog.forItem(stack.getItem().getRegistryName());
        if (sourceItem == stack.getItem() && set != null && source.equals(set.source())) {
            CURRENT.set(new Capture(stack, lines, set));
        }
    }

    public static boolean append(List<Object> lines, Object line) {
        boolean appended = lines.add(line);
        Capture capture = CURRENT.get();
        if (appended && capture != null && capture.list.get() == lines) {
            capture.record(line);
        }
        return appended;
    }

    public static IntegrationSet capturedSet(List<?> lines) {
        Capture capture = CURRENT.get();
        return capture != null && capture.list.get() == lines ? capture.set : null;
    }

    public static void beginJewels(ItemStack stack, List<String> lines, Object sourceItem, String source,
                                   int activeCount, int lineCount) {
        begin(stack, lines, sourceItem, source);
        Capture capture = CURRENT.get();
        if (capture != null) {
            capture.activeJewels = activeCount;
            capture.jewelsLines = lineCount;
        }
    }

    public static void recordJawmsInsertion(List<String> lines, String heading, String replacement) {
        Capture capture = CURRENT.get();
        if (capture != null && capture.list.get() == lines && heading.equals(capture.heading)) {
            capture.jawmsInsertions++;
            capture.jawmsLine = replacement;
        }
    }

    static OwnedTooltipLines take(ItemStack stack, List<String> lines, String expectedJawmsLine) {
        Capture capture = CURRENT.get();
        CURRENT.remove();
        if (capture == null || capture.item.get() != stack || capture.list.get() != lines) {
            return null;
        }
        if (capture.activeJewels >= 0) {
            return capture.ownedJewels();
        }
        if (CqrSource.MOD_ID.equals(capture.set.source())) {
            return ClientHooks.verifiedCqrTooltipSource() && capture.count == 1
                    ? CqrTooltipEvidence.owned(capture.set, capture.heading) : null;
        }
        if (EndExpansionSource.MOD_ID.equals(capture.set.source())) {
            return ClientHooks.verifiedEndExpansionTooltipSource() && capture.count == 1
                    ? EndExpansionTooltipEvidence.owned(capture.set, capture.heading) : null;
        }
        if (DungeonAdditionsSource.MOD_ID.equals(capture.set.source())) {
            return ClientHooks.verifiedDungeonAdditionsTooltipSource() && capture.count == 1
                    ? DungeonAdditionsTooltipEvidence.owned(capture.set, capture.heading) : null;
        }
        if (capture.set == StygianSource.LUNAR) {
            return ClientHooks.verifiedStygianTooltipSource() && capture.count == 1
                    ? StygianTooltipEvidence.owned(capture.heading) : null;
        }
        return expectedJawmsLine == null ? capture.ownedPair() : capture.ownedJawmsPair(lines, expectedJawmsLine);
    }

    static void clear() {
        CURRENT.remove();
    }

    static final class Capture {
        private final WeakReference<ItemStack> item;
        private final WeakReference<List<?>> list;
        private final IntegrationSet set;
        private int count;
        private String heading;
        private String bonus;
        private String jawmsLine;
        private int jawmsInsertions;
        private int activeJewels = -1;
        private int jewelsLines;
        private List<String> ownedJewels;

        Capture(ItemStack stack, List<String> lines, IntegrationSet set) {
            item = new WeakReference<>(stack);
            list = new WeakReference<>(lines);
            this.set = set;
        }

        void record(Object line) {
            count++;
            if (activeJewels >= 0 && line instanceof String) {
                if (ownedJewels == null) {
                    ownedJewels = new ArrayList<>();
                }
                ownedJewels.add((String) line);
            }
            if (line instanceof String) {
                if (count == 1) {
                    heading = (String) line;
                } else if (count == 2) {
                    bonus = (String) line;
                }
            }
        }

        private OwnedTooltipLines ownedJewels() {
            return ownedJewels != null && count == jewelsLines && ownedJewels.size() == jewelsLines
                    ? new OwnedTooltipLines(ownedJewels, activeJewels) : null;
        }

        OwnedTooltipLines ownedPair() {
            return count == 2 && heading != null && bonus != null ? new OwnedTooltipLines(heading, bonus) : null;
        }

        private OwnedTooltipLines ownedJawmsPair(List<String> lines, String expected) {
            return count == 2 && jawmsInsertions == 1 && heading != null && bonus != null
                    && expected.equals(jawmsLine) && !lines.contains(bonus)
                    && Collections.frequency(lines, expected) == 1
                    ? new OwnedTooltipLines(heading, jawmsLine) : null;
        }
    }
}
