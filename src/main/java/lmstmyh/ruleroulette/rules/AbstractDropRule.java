package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.RuleRoulette;
import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.Rule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleTier;
import lmstmyh.ruleroulette.core.RouletteManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** Shared block + mob drop multiplier. Subclasses only pick a factor. */
public abstract class AbstractDropRule extends AbstractRule {

    private final int factor;

    protected AbstractDropRule(String path, RuleCategory category, RuleTier tier,
                                int weight, int seconds, int factor) {
        super(path, category, tier, weight, seconds);
        this.factor = factor;
    }

    public int factor() {
        return factor;
    }

    public static int activeFactor() {
        int factor = 1;
        for (Rule rule : RouletteManager.activeRulesSnapshot()) {
            if (rule instanceof AbstractDropRule drop) {
                factor = Math.max(factor, drop.factor());
            }
        }
        return factor;
    }

    @Mod.EventBusSubscriber(modid = RuleRoulette.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class Handler {

        private Handler() {
        }

        @SubscribeEvent
        public static void onLivingDrops(LivingDropsEvent event) {
            int factor = activeFactor();
            if (factor <= 1) {
                return;
            }
            for (ItemEntity drop : event.getDrops()) {
                ItemStack stack = drop.getItem();
                stack.setCount(stack.getCount() * factor);
            }
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void onBlockBreak(BlockEvent.BreakEvent event) {
            if (event.isCanceled()) {
                return;
            }
            int factor = activeFactor();
            if (factor <= 1 || !(event.getLevel() instanceof ServerLevel level)) {
                return;
            }
            BlockPos pos = event.getPos();
            BlockState state = event.getState();
            BlockEntity blockEntity = level.getBlockEntity(pos);
            List<ItemStack> drops = Block.getDrops(state, level, pos, blockEntity,
                    event.getPlayer(), event.getPlayer().getMainHandItem());
            for (ItemStack drop : drops) {
                int extra = drop.getCount() * (factor - 1);
                while (extra > 0) {
                    int size = Math.min(extra, Math.max(1, drop.getMaxStackSize()));
                    ItemStack copy = drop.copy();
                    copy.setCount(size);
                    Block.popResource(level, pos, copy);
                    extra -= size;
                }
            }
        }
    }
}
