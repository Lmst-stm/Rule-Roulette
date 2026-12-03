package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.RuleRoulette;
import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleTier;
import lmstmyh.ruleroulette.core.RText;
import lmstmyh.ruleroulette.core.RouletteManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Blocks crafting-table use; the 2x2 inventory grid still works (documented limit). */
public final class NoCraftingRule extends AbstractRule {

    public NoCraftingRule() {
        super("no_crafting", RuleCategory.DEBUFF, RuleTier.HARD, 6, 120);
    }

    @Mod.EventBusSubscriber(modid = RuleRoulette.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class Handler {

        private Handler() {
        }

        @SubscribeEvent
        public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
            if (!RouletteManager.isRuleActive(new net.minecraft.resources.ResourceLocation(
                    RuleRoulette.MODID, "no_crafting"))) {
                return;
            }
            var state = event.getWorld().getBlockState(event.getPos());
            if (state.is(Blocks.CRAFTING_TABLE)) {
                event.setCanceled(true);
                if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
                    player.displayClientMessage(
                            RText.translatable("rule.ruleroulette.no_crafting.blocked"), true);
                }
            }
        }
    }
}
