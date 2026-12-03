package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleContext;
import lmstmyh.ruleroulette.core.RuleTier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

import java.util.Set;

/** Locks the world clock to a fixed time. */
public final class TimeLockRule extends AbstractRule {

    public static final ResourceLocation NIGHT = ResourceLocation.fromNamespaceAndPath("ruleroulette", "eternal_night");
    public static final ResourceLocation DAY = ResourceLocation.fromNamespaceAndPath("ruleroulette", "eternal_day");
    public static final ResourceLocation WARP = ResourceLocation.fromNamespaceAndPath("ruleroulette", "time_warp");

    private final long targetTime;
    private long previousTime = -1L;

    public TimeLockRule(String path, RuleCategory category, RuleTier tier,
                        int weight, int seconds, long targetTime) {
        super(path, category, tier, weight, seconds);
        this.targetTime = targetTime;
    }

    @Override
    public Set<ResourceLocation> conflicts() {
        return targetTime == 6000L ? Set.of(NIGHT, WARP) : Set.of(DAY, WARP);
    }

    @Override
    public void onApply(RuleContext ctx) {
        ServerLevel level = ctx.level();
        previousTime = level.getDayTime();
        level.setDayTime(targetTime);
    }

    @Override
    public void onTick(RuleContext ctx) {
        ServerLevel level = ctx.level();
        if (level.getDayTime() != targetTime) {
            level.setDayTime(targetTime);
        }
    }

    @Override
    public void onExpire(RuleContext ctx) {
        if (previousTime >= 0L) {
            ctx.level().setDayTime(previousTime);
        }
        previousTime = -1L;
    }
}
