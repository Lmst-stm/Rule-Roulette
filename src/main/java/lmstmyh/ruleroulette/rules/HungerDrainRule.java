package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.RuleRoulette;
import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleContext;
import lmstmyh.ruleroulette.core.RuleTier;
import lmstmyh.ruleroulette.core.RouletteManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Hunger drains five times faster. */
public final class HungerDrainRule extends AbstractRule {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(RuleRoulette.MODID, "hunger_drain");

    public HungerDrainRule() {
        super("hunger_drain", RuleCategory.DEBUFF, RuleTier.NORMAL, 8, 180);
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
        public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
            if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
                return;
            }
            if (!RouletteManager.isRuleActive(ID) || player.tickCount % 20 != 0) {
                return;
            }
            player.causeFoodExhaustion(0.25F);
        }
    }
}
