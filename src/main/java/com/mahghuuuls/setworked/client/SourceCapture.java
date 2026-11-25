package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.integration.IntegrationCatalog;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import net.minecraft.item.ItemStack;

import java.lang.ref.WeakReference;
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

        Capture(ItemStack stack, List<String> lines, IntegrationSet set) {
            item = new WeakReference<>(stack);
            list = new WeakReference<>(lines);
            this.set = set;
        }

        void record(Object line) {
            count++;
            if (line instanceof String) {
                if (count == 1) {
                    heading = (String) line;
                } else if (count == 2) {
                    bonus = (String) line;
                }
            }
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
