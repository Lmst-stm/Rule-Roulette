package lmstmyh.ruleroulette.core;

import net.minecraft.resources.ResourceLocation;

/** A rule that is currently active, with its start/end tick. */
public record RuleInstance(ResourceLocation id, long startTick, long endTick) {

    public boolean expired(long now) {
        return now >= endTick;
    }
}
