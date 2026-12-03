package lmstmyh.ruleroulette.core;

/**
 * Difficulty tier, used to bias the draw and to let admins filter the pool.
 * EASY rules are gentle, CHAOS rules can end a run.
 */
public enum RuleTier {
    EASY,
    NORMAL,
    HARD,
    CHAOS
}
