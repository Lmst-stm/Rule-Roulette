package lmstmyh.ruleroulette.core;

import lmstmyh.ruleroulette.rules.DropX2Rule;
import lmstmyh.ruleroulette.rules.DropX5Rule;
import lmstmyh.ruleroulette.rules.EffectRule;
import lmstmyh.ruleroulette.rules.EternalNightRule;
import lmstmyh.ruleroulette.rules.FastHandsRule;
import lmstmyh.ruleroulette.rules.HungerDrainRule;
import lmstmyh.ruleroulette.rules.InventoryShuffleRule;
import lmstmyh.ruleroulette.rules.ItemRainRule;
import lmstmyh.ruleroulette.rules.LavaRiseRule;
import lmstmyh.ruleroulette.rules.MobBuffRule;
import lmstmyh.ruleroulette.rules.NoCraftingRule;
import lmstmyh.ruleroulette.rules.NoHungerRule;
import lmstmyh.ruleroulette.rules.NoRegenRule;
import lmstmyh.ruleroulette.rules.OneHeartRule;
import lmstmyh.ruleroulette.rules.RandomTeleportRule;
import lmstmyh.ruleroulette.rules.TimeLockRule;
import lmstmyh.ruleroulette.rules.TimeWarpRule;
import lmstmyh.ruleroulette.rules.WaveRule;
import lmstmyh.ruleroulette.rules.WeatherRule;
import lmstmyh.ruleroulette.rules.WorldShrinkRule;
import lmstmyh.ruleroulette.rules.XpX2Rule;
import lmstmyh.ruleroulette.rules.XpX5Rule;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;

/** The built-in rule pool (35 rules, 8 EASY / 13 NORMAL / 9 HARD / 5 CHAOS). */
public final class Rules {

    private Rules() {
    }

    public static void bootstrap() {
        if (RuleRegistry.size() > 0) {
            return;
        }

        // ---- BUFF ----------------------------------------------------------
        register(new DropX2Rule());
        register(new DropX5Rule());
        register(new XpX2Rule());
        register(new XpX5Rule());
        register(new FastHandsRule());
        register(new EffectRule("night_vision", RuleCategory.BUFF, RuleTier.EASY, 8, 180,
                new EffectRule.Spec(MobEffects.NIGHT_VISION, 0)));
        register(new EffectRule("jump_boost", RuleCategory.BUFF, RuleTier.EASY, 8, 120,
                new EffectRule.Spec(MobEffects.JUMP, 1)));
        register(new EffectRule("slow_fall", RuleCategory.BUFF, RuleTier.EASY, 6, 180,
                new EffectRule.Spec(MobEffects.SLOW_FALLING, 0)));
        register(new EffectRule("strength", RuleCategory.BUFF, RuleTier.NORMAL, 8, 120,
                new EffectRule.Spec(MobEffects.DAMAGE_BOOST, 1)));
        register(new EffectRule("regeneration", RuleCategory.BUFF, RuleTier.NORMAL, 8, 120,
                new EffectRule.Spec(MobEffects.REGENERATION, 1)));
        register(new ItemRainRule());
        register(new NoHungerRule());

        // ---- DEBUFF --------------------------------------------------------
        register(new HungerDrainRule());
        register(new NoRegenRule());
        register(new EffectRule("weakness", RuleCategory.DEBUFF, RuleTier.NORMAL, 8, 120,
                new EffectRule.Spec(MobEffects.WEAKNESS, 0)));
        register(new EffectRule("slowness", RuleCategory.DEBUFF, RuleTier.NORMAL, 8, 120,
                new EffectRule.Spec(MobEffects.MOVEMENT_SLOWDOWN, 1)));
        register(new EffectRule("blindness", RuleCategory.DEBUFF, RuleTier.HARD, 6, 60,
                new EffectRule.Spec(MobEffects.BLINDNESS, 0)));
        register(new EffectRule("mining_fatigue", RuleCategory.DEBUFF, RuleTier.HARD, 6, 120,
                new EffectRule.Spec(MobEffects.DIG_SLOWDOWN, 2)));
        register(new NoCraftingRule());
        register(new EternalNightRule());
        register(new MobBuffRule("mob_health", RuleCategory.DEBUFF, RuleTier.HARD, 8, 180,
                2.0D, 1.0D, 1.0D, false));
        register(new MobBuffRule("mob_damage", RuleCategory.DEBUFF, RuleTier.HARD, 8, 180,
                1.0D, 1.5D, 1.0D, false));
        register(new MobBuffRule("mob_speed", RuleCategory.DEBUFF, RuleTier.NORMAL, 6, 180,
                1.0D, 1.0D, 1.4D, false));
        register(new LavaRiseRule("lava_rise", RuleCategory.DEBUFF, RuleTier.HARD, 5, 180, 10));
        register(new LavaRiseRule("lava_rise_fast", RuleCategory.DEBUFF, RuleTier.CHAOS, 4, 120, 4));

        // ---- NEUTRAL / CHAOS ----------------------------------------------
        register(new TimeWarpRule());
        register(new WeatherRule());
        register(new RandomTeleportRule());
        register(new WorldShrinkRule());
        register(new WaveRule("mob_swarm", RuleCategory.DEBUFF, RuleTier.HARD, 8, 180,
                5, 30, false, EntityType.ZOMBIE, EntityType.SKELETON, EntityType.SPIDER));
        register(new WaveRule("mob_army", RuleCategory.DEBUFF, RuleTier.CHAOS, 5, 180,
                10, 45, true, EntityType.ZOMBIE, EntityType.HUSK, EntityType.CREEPER));
        register(new MobBuffRule("invisible_mobs", RuleCategory.DEBUFF, RuleTier.CHAOS, 5, 180,
                1.0D, 1.0D, 1.0D, true));
        register(new InventoryShuffleRule());
        register(new TimeLockRule("eternal_day", RuleCategory.NEUTRAL, RuleTier.EASY, 6, 120, 6000L));
        register(new OneHeartRule());
    }

    private static void register(Rule rule) {
        RuleRegistry.register(rule);
    }
}
