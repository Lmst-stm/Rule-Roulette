package lmstmyh.ruleroulette.core;

import java.util.Locale;

/** How the roulette decides when to draw the next rule. */
public enum RouletteMode {
    /** Draw automatically every {@code intervalSeconds}. */
    INTERVAL,
    /** Only draw on {@code /roulette spin}. */
    MANUAL,
    /** Like interval, but debuff weight grows every round. */
    ESCALATION;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static RouletteMode byId(String raw) {
        if (raw != null) {
            for (RouletteMode mode : values()) {
                if (mode.id().equalsIgnoreCase(raw.trim())) {
                    return mode;
                }
            }
        }
        return INTERVAL;
    }
}
