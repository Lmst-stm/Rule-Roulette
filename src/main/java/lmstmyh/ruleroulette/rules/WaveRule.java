package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.RuleRoulette;
import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.Rule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleTier;
import lmstmyh.ruleroulette.core.RouletteManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Random;

/** Repeatedly spawns waves of mobs around players. */
public final class WaveRule extends AbstractRule {

    private final int count;
    private final int intervalTicks;
    private final boolean reinforced;
    private final List<EntityType<?>> types;

    public WaveRule(String path, RuleCategory category, RuleTier tier, int weight, int seconds,
                    int count, int intervalSeconds, boolean reinforced, EntityType<?>... types) {
        super(path, category, tier, weight, seconds);
        this.count = count;
        this.intervalTicks = intervalSeconds * 20;
        this.reinforced = reinforced;
        this.types = List.of(types);
    }

    private void spawnWave(ServerLevel level, ServerPlayer player) {
        RouletteManager manager = RouletteManager.get();
        if (manager == null) {
            return;
        }
        for (int i = 0; i < count; i++) {
            if (!manager.consumeSpawnBudget(1)) {
                return;
            }
            double x = player.getX() + (level.random.nextDouble() - 0.5D) * 24.0D;
            double z = player.getZ() + (level.random.nextDouble() - 0.5D) * 24.0D;
            int y = (int) Math.floor(player.getY()) + level.random.nextInt(4);
            BlockPos pos = new BlockPos((int) x, y, (int) z);
            if (!level.isEmptyBlock(pos)) {
                y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
                        (int) x, (int) z);
                pos = new BlockPos((int) x, y, (int) z);
            }
            EntityType<?> type = types.get(level.random.nextInt(types.size()));
            Entity entity = type.create(level);
            if (entity == null) {
                continue;
            }
            entity.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                    level.random.nextFloat() * 360.0F, 0.0F);
            level.addFreshEntity(entity);
            if (reinforced && entity instanceof net.minecraft.world.entity.Mob mob) {
                mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH)
                        .addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                                java.util.UUID.nameUUIDFromBytes("ruleroulette:wave".getBytes()),
                                "ruleroulette:wave_reinforced",
                                1.0D,
                                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_TOTAL));
                mob.setHealth(mob.getMaxHealth());
            }
        }
    }

    @Mod.EventBusSubscriber(modid = RuleRoulette.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class Handler {

        private Handler() {
        }

        @SubscribeEvent
        public static void onServerTick(TickEvent.ServerTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            List<Rule> active = RouletteManager.activeRulesSnapshot();
            if (active.isEmpty()) {
                return;
            }
            MinecraftServer server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
            long tick = server.getTickCount();
            for (Rule rule : active) {
                if (!(rule instanceof WaveRule wave) || tick % wave.intervalTicks != 0) {
                    continue;
                }
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    wave.spawnWave((ServerLevel) player.getLevel(), player);
                }
            }
        }
    }

    /** Deterministic shuffle helper kept for future wave pattern work. */
    static int pickIndex(Random random, int size) {
        return random.nextInt(size);
    }
}
