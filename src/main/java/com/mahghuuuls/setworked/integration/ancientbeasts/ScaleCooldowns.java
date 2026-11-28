package com.mahghuuuls.setworked.integration.ancientbeasts;

/** The pinned source's two independent cooldowns in game ticks. */
public final class ScaleCooldowns {
    private final int hurtTicks;
    private final int interactionTicks;

    private ScaleCooldowns(int hurtTicks, int interactionTicks) {
        this.hurtTicks = hurtTicks;
        this.interactionTicks = interactionTicks;
    }

    public static ScaleCooldowns verified(int hurtTicks, int interactionTicks) {
        return hurtTicks >= 0 && interactionTicks >= 0 ? new ScaleCooldowns(hurtTicks, interactionTicks) : null;
    }

    public int hurtTicks() {
        return hurtTicks;
    }

    public int interactionTicks() {
        return interactionTicks;
    }
}
