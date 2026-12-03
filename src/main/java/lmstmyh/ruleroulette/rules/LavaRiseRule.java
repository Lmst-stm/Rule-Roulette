package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.RuleRoulette;
import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.Rule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleContext;
import lmstmyh.ruleroulette.core.RuleTier;
import lmstmyh.ruleroulette.core.RouletteManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** Raises a lava plane around world spawn, one layer every N ticks. */
public final class LavaRiseRule extends AbstractRule {

    private static final int MAX_Y = 40;
    private static final int RADIUS = 16;

    private final int intervalTicks;
    private int currentY = Integer.MIN_VALUE;

    public LavaRiseRule(String path, RuleCategory category, RuleTier tier,
                        int weight, int seconds, int intervalSeconds) {
        super(path, category, tier, weight, seconds);
        this.intervalTicks = intervalSeconds * 20;
    }

    @Override
    public void onApply(RuleContext ctx) {
        ServerLevel level = ctx.level();
        int base = level.getSharedSpawnPos().getY();
        currentY = Math.max(level.getMinBuildHeight() + 8, base - 16);
    }

    @Override
    public void onTick(RuleContext ctx) {
        ServerLevel level = ctx.level();
        if (level.getGameTime() % intervalTicks != 0 || currentY >= MAX_Y) {
            return;
        }
        BlockPos center = level.getSharedSpawnPos();
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                BlockPos pos = new BlockPos(center.getX() + dx, currentY, center.getZ() + dz);
                if (level.isEmptyBlock(pos)) {
                    level.setBlock(pos, Blocks.LAVA.defaultBlockState(), 2);
                }
            }
        }
        currentY++;
    }
}
