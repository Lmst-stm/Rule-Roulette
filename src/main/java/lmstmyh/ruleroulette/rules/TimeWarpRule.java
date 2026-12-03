package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleContext;
import lmstmyh.ruleroulette.core.RuleTier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

import java.util.Set;

/** Day/night cycle runs roughly 20x faster. */
public final class TimeWarpRule extends AbstractRule {

    public TimeWarpRule() {
        super("time_warp", RuleCategory.NEUTRAL, RuleTier.NORMAL, 5, 120);
    }

    @Override
    public Set<ResourceLocation> conflicts() {
        return Set.of(TimeLockRule.NIGHT, TimeLockRule.DAY);
    }

    @Override
    public void onTick(RuleContext ctx) {
        ServerLevel level = ctx.level();
        level.setDayTime(level.getDayTime() + 19L);
    }
}
