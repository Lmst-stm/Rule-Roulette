package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleContext;
import lmstmyh.ruleroulette.core.RuleTier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.border.WorldBorder;

/** Shrinks the world border one block per second, then restores it. */
public final class WorldShrinkRule extends AbstractRule {

    private double previousSize = -1.0D;

    public WorldShrinkRule() {
        super("world_shrink", RuleCategory.NEUTRAL, RuleTier.HARD, 4, 180);
    }

    @Override
    public void onApply(RuleContext ctx) {
        WorldBorder border = ctx.level().getWorldBorder();
        previousSize = border.getSize();
    }

    @Override
    public void onTick(RuleContext ctx) {
        ServerLevel level = ctx.level();
        if (level.getGameTime() % 20 != 0) {
            return;
        }
        WorldBorder border = level.getWorldBorder();
        double target = Math.max(64.0D, border.getSize() - 1.0D);
        if (target < border.getSize()) {
            border.setSize(target);
        }
    }

    @Override
    public void onExpire(RuleContext ctx) {
        if (previousSize > 0.0D) {
            ctx.level().getWorldBorder().setSize(previousSize);
        }
        previousSize = -1.0D;
    }
}
