package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.RuleRoulette;
import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleTier;
import lmstmyh.ruleroulette.core.RouletteManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Cancels natural healing for players. */
public final class NoRegenRule extends AbstractRule {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(RuleRoulette.MODID, "no_regen");

    public NoRegenRule() {
        super("no_regen", RuleCategory.DEBUFF, RuleTier.NORMAL, 6, 180);
    }

    @Mod.EventBusSubscriber(modid = RuleRoulette.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class Handler {

        private Handler() {
        }

        @SubscribeEvent
        public static void onHeal(LivingHealEvent event) {
            if (event.getEntity() instanceof Player && RouletteManager.isRuleActive(ID)) {
                event.setCanceled(true);
            }
        }
    }
}
