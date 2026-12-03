package lmstmyh.ruleroulette.config;

import lmstmyh.ruleroulette.core.RouletteMode;
import lmstmyh.ruleroulette.core.RoulettePreset;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

/** Forge common config. Read live through getters; no caching inside rules. */
public final class RRConfig {

    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.EnumValue<RouletteMode> MODE;
    public static final ForgeConfigSpec.EnumValue<RoulettePreset> PRESET;
    public static final ForgeConfigSpec.IntValue INTERVAL_SECONDS;
    public static final ForgeConfigSpec.BooleanValue ANNOUNCE_TITLE;
    public static final ForgeConfigSpec.BooleanValue ANNOUNCE_ACTIONBAR;
    public static final ForgeConfigSpec.BooleanValue PLAY_SOUND;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> ALLOWED_DIMENSIONS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> DISABLED_RULES;

    public static final ForgeConfigSpec.IntValue MAX_CONCURRENT_RULES;
    public static final ForgeConfigSpec.IntValue MAX_SPAWNED_ENTITIES;
    public static final ForgeConfigSpec.DoubleValue TPS_GUARD_MSPT;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("General roulette settings").push("general");
        ENABLED = builder.comment("Master switch. When false the mod does nothing.")
                .define("enabled", true);
        MODE = builder.comment("interval / manual / escalation")
                .defineEnum("mode", RouletteMode.INTERVAL);
        PRESET = builder.comment("casual / standard / chaos / hardcore")
                .defineEnum("preset", RoulettePreset.STANDARD);
        INTERVAL_SECONDS = builder.comment("Seconds between automatic draws")
                .defineInRange("intervalSeconds", 300, 10, 3600);
        ANNOUNCE_TITLE = builder.comment("Show a title when a rule starts")
                .define("announceTitle", true);
        ANNOUNCE_ACTIONBAR = builder.comment("Show the countdown in the action bar")
                .define("announceActionBar", true);
        PLAY_SOUND = builder.comment("Play a vanilla sound on rule change")
                .define("playSound", true);
        ALLOWED_DIMENSIONS = builder.comment("Rules only act in these dimensions")
                .defineListAllowEmpty("allowedDimensions",
                        List.of("minecraft:overworld"),
                        o -> o instanceof String s && !s.isBlank());
        DISABLED_RULES = builder.comment("Rule ids that never enter the draw, e.g. ruleroulette:lava_rise")
                .defineListAllowEmpty("disabledRules", List.of(),
                        o -> o instanceof String s && !s.isBlank());
        builder.pop();

        builder.comment("Safety limits").push("limits");
        MAX_CONCURRENT_RULES = builder.comment("How many rules may be active at once")
                .defineInRange("maxConcurrentRules", 1, 1, 3);
        MAX_SPAWNED_ENTITIES = builder.comment("Hard cap for entities spawned by this mod")
                .defineInRange("maxSpawnedEntities", 200, 0, 2000);
        TPS_GUARD_MSPT = builder.comment("Auto-stop when MSPT stays above this for 10s")
                .defineInRange("tpsGuardMspt", 40.0D, 10.0D, 200.0D);
        builder.pop();

        SPEC = builder.build();
    }

    private RRConfig() {
    }
}
