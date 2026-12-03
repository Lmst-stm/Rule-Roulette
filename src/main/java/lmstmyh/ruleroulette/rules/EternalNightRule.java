package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.RuleRoulette;
import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleContext;
import lmstmyh.ruleroulette.core.RuleTier;
import lmstmyh.ruleroulette.core.RouletteManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.entity.player.SleepingTimeCheckEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Locks the world at midnight and forbids sleeping. */
public final class EternalNightRule extends AbstractRule {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(RuleRoulette.MODID, "eternal_night");
    private static final long MIDNIGHT = 18000L;

    private long previousTime = -1L;

    public EternalNightRule() {
        super("eternal_night", RuleCategory.DEBUFF, RuleTier.HARD, 6, 300);
    }

    @Override
    public void onApply(RuleContext ctx) {
        ServerLevel level = ctx.level();
        previousTime = level.getDayTime();
        level.setDayTime(MIDNIGHT);
    }

    @Override
    public void onTick(RuleContext ctx) {
        ServerLevel level = ctx.level();
        if (level.getDayTime() != MIDNIGHT) {
            level.setDayTime(MIDNIGHT);
        }
    }

    @Override
    public void onExpire(RuleContext ctx) {
        if (previousTime >= 0L) {
            ctx.level().setDayTime(previousTime);
        }
        previousTime = -1L;
    }

    @Mod.EventBusSubscriber(modid = RuleRoulette.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class Handler {

        private Handler() {
        }

        @SubscribeEvent
        public static void onSleepCheck(SleepingTimeCheckEvent event) {
            if (RouletteManager.isRuleActive(ID)) {
                event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
            }
        }
    }
}
