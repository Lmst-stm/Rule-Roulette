package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.RuleRoulette;
import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleContext;
import lmstmyh.ruleroulette.core.RuleTier;
import lmstmyh.ruleroulette.core.RouletteManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** Every few seconds a small pile of useful items falls from the sky. */
public final class ItemRainRule extends AbstractRule {

    public static final ResourceLocation ID = new ResourceLocation(RuleRoulette.MODID, "item_rain");

    private static final List<Item> POOL = List.of(
            Items.BREAD, Items.APPLE, Items.COOKED_BEEF, Items.IRON_INGOT, Items.GOLD_INGOT,
            Items.COAL, Items.TORCH, Items.ARROW, Items.OAK_LOG, Items.WHEAT,
            Items.EXPERIENCE_BOTTLE, Items.GOLDEN_APPLE, Items.DIAMOND, Items.EMERALD);

    public ItemRainRule() {
        super("item_rain", RuleCategory.BUFF, RuleTier.NORMAL, 8, 120);
    }

    @Override
    public void onApply(RuleContext ctx) {
    }

    @Override
    public void onExpire(RuleContext ctx) {
    }

    @Mod.EventBusSubscriber(modid = RuleRoulette.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class Handler {

        private Handler() {
        }

        @SubscribeEvent
        public static void onServerTick(TickEvent.ServerTickEvent event) {
            if (event.phase != TickEvent.Phase.END || !RouletteManager.isRuleActive(ID)) {
                return;
            }
            MinecraftServer server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
            if (server.getTickCount() % 100 != 0) {
                return;
            }
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                ServerLevel level = (ServerLevel) player.getLevel();
                for (int i = 0; i < 3; i++) {
                    double x = player.getX() + (level.random.nextDouble() - 0.5D) * 10.0D;
                    double y = player.getY() + 8.0D + level.random.nextInt(5);
                    double z = player.getZ() + (level.random.nextDouble() - 0.5D) * 10.0D;
                    Item item = POOL.get(level.random.nextInt(POOL.size()));
                    ItemEntity entity = new ItemEntity(level, x, y, z, new ItemStack(item));
                    entity.setDeltaMovement(0.0D, -0.2D, 0.0D);
                    level.addFreshEntity(entity);
                }
            }
        }
    }
}
