package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleContext;
import lmstmyh.ruleroulette.core.RuleTier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;

/** Teleports every player to a random spot within 500 blocks. */
public final class RandomTeleportRule extends AbstractRule {

    public RandomTeleportRule() {
        super("random_teleport", RuleCategory.NEUTRAL, RuleTier.NORMAL, 6, 180);
    }

    @Override
    public void onTick(RuleContext ctx) {
        ServerLevel level = ctx.level();
        if (level.getGameTime() % 1200 != 0) {
            return;
        }
        for (ServerPlayer player : ctx.players()) {
            double x = player.getX() + (ctx.random().nextDouble() - 0.5D) * 1000.0D;
            double z = player.getZ() + (ctx.random().nextDouble() - 0.5D) * 1000.0D;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) x, (int) z);
            BlockPos target = new BlockPos((int) x, y, (int) z);
            if (!level.hasChunkAt(target)) {
                continue;
            }
            player.teleportTo(level, x + 0.5D, y, z + 0.5D, java.util.Set.of(), player.getYRot(), player.getXRot(), true);
        }
    }
}
