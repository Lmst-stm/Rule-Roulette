package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleContext;
import lmstmyh.ruleroulette.core.RuleTier;
import net.minecraft.server.level.ServerLevel;

/** Forces a thunderstorm for the whole rule duration. */
public final class WeatherRule extends AbstractRule {

    public WeatherRule() {
        super("storm", RuleCategory.NEUTRAL, RuleTier.NORMAL, 5, 120);
    }

    @Override
    public void onApply(RuleContext ctx) {
        ServerLevel level = ctx.level();
        level.setWeatherParameters(0, 20 * 600, true, true);
    }

    @Override
    public void onExpire(RuleContext ctx) {
        ServerLevel level = ctx.level();
        level.setWeatherParameters(20 * 600, 0, false, false);
    }
}
