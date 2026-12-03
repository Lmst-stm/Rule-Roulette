package lmstmyh.ruleroulette.core;

/** Immutable snapshot used by commands (and later by the HUD). */
public record RouletteStatus(
        boolean running,
        RouletteMode mode,
        RoulettePreset preset,
        Rule currentRule,
        int ticksRemaining,
        int round,
        long seed
) {
}
