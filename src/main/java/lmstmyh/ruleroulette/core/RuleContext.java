package lmstmyh.ruleroulette.core;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import java.util.Random;

import java.util.List;

/**
 * Read-only runtime context handed to a rule. Rules must not mutate the manager
 * through it; all scheduling lives in {@link RouletteManager}.
 */
public record RuleContext(
        ServerLevel level,
        long roundSeed,
        Random random,
        List<ServerPlayer> players,
        RuleInstance instance
) {
}
