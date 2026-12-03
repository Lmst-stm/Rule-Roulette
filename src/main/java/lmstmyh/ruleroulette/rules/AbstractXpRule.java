package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.RuleRoulette;
import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.Rule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleTier;
import lmstmyh.ruleroulette.core.RouletteManager;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Shared experience multiplier. */
public abstract class AbstractXpRule extends AbstractRule {

    private final int factor;

    protected AbstractXpRule(String path, RuleCategory category, RuleTier tier,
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
            if (rule instanceof AbstractXpRule xp) {
                factor = Math.max(factor, xp.factor());
            }
        }
        return factor;
    }

    @Mod.EventBusSubscriber(modid = RuleRoulette.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class Handler {

        private Handler() {
        }

        @SubscribeEvent
        public static void onExperienceDrop(LivingExperienceDropEvent event) {
            int factor = activeFactor();
            if (factor > 1) {
                event.setDroppedExperience(event.getDroppedExperience() * factor);
            }
        }
    }
}
