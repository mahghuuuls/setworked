package com.mahghuuuls.setworked.client;

import com.mahghuuuls.setworked.integration.IntegrationCatalog;
import com.mahghuuuls.setworked.integration.IntegrationSet;
import net.minecraft.item.ItemStack;

import java.lang.ref.WeakReference;
import java.util.List;

public final class SourceCapture {
    private static final ThreadLocal<Capture> CURRENT = new ThreadLocal<>();

    private SourceCapture() {
    }

    public static void begin(ItemStack stack, List<String> lines, Object sourceItem, String source) {
        CURRENT.remove();
        IntegrationSet set = IntegrationCatalog.forItem(stack.getItem().getRegistryName());
        if (sourceItem == stack.getItem() && set != null && source.equals(set.source())) {
            CURRENT.set(new Capture(stack, lines));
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

    public static boolean isCapturing(List<?> lines) {
        Capture capture = CURRENT.get();
        return capture != null && capture.list.get() == lines;
    }

    static OwnedTooltipLines take(ItemStack stack, List<String> lines) {
        Capture capture = CURRENT.get();
        CURRENT.remove();
        return capture != null && capture.item.get() == stack && capture.list.get() == lines
                ? capture.ownedPair() : null;
    }

    static void clear() {
        CURRENT.remove();
    }

    static final class Capture {
        private final WeakReference<ItemStack> item;
        private final WeakReference<List<?>> list;
        private int count;
        private String heading;
        private String bonus;

        Capture(ItemStack stack, List<String> lines) {
            item = new WeakReference<>(stack);
            list = new WeakReference<>(lines);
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
    }
}
