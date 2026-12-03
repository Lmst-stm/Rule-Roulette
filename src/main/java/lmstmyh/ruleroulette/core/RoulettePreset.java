package lmstmyh.ruleroulette.core;

import java.util.Locale;

/** Weight template + pacing preset. */
public enum RoulettePreset {
    CASUAL("casual", 2.0, 0.5, 360, 1),
    STANDARD("standard", 1.0, 1.0, 300, 1),
    CHAOS("chaos", 1.0, 2.0, 180, 2),
    HARDCORE("hardcore", 0.0, 1.0, 240, 1);

    private final String id;
    private final double buffMultiplier;
    private final double debuffMultiplier;
    private final int intervalSeconds;
    private final int maxConcurrent;

    RoulettePreset(String id, double buffMultiplier, double debuffMultiplier,
                   int intervalSeconds, int maxConcurrent) {
        this.id = id;
        this.buffMultiplier = buffMultiplier;
        this.debuffMultiplier = debuffMultiplier;
        this.intervalSeconds = intervalSeconds;
        this.maxConcurrent = maxConcurrent;
    }

    public String id() {
        return id;
    }

    public double buffMultiplier() {
        return buffMultiplier;
    }

    public double debuffMultiplier() {
        return debuffMultiplier;
    }

    public int intervalSeconds() {
        return intervalSeconds;
    }

    public int maxConcurrent() {
        return maxConcurrent;
    }

    public static RoulettePreset byId(String raw) {
        if (raw != null) {
            for (RoulettePreset preset : values()) {
                if (preset.id.equalsIgnoreCase(raw.trim())) {
                    return preset;
                }
            }
        }
        return STANDARD;
    }

    public static String[] ids() {
        RoulettePreset[] all = values();
        String[] out = new String[all.length];
        for (int i = 0; i < all.length; i++) {
            out[i] = all[i].id;
        }
        return out;
    }

    @Override
    public String toString() {
        return id == null ? name().toLowerCase(Locale.ROOT) : id;
    }
}
