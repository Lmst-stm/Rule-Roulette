package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleContext;
import lmstmyh.ruleroulette.core.RuleTier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Generic potion-effect rule: one or more effects for the rule duration. */
public final class EffectRule extends AbstractRule {

    public record Spec(Holder<MobEffect> effect, int amplifier) {
    }

    private final List<Spec> specs;
    private final Set<UUID> affected = new HashSet<>();

    public EffectRule(String path, RuleCategory category, RuleTier tier,
                      int weight, int seconds, Spec... specs) {
        super(path, category, tier, weight, seconds);
        this.specs = List.of(specs);
    }

    @Override
    public void onApply(RuleContext ctx) {
        int duration = defaultDurationTicks() + 60;
        for (ServerPlayer player : ctx.players()) {
            for (Spec spec : specs) {
                player.addEffect(new MobEffectInstance(spec.effect(), duration, spec.amplifier(),
                        false, false, false));
            }
            affected.add(player.getUUID());
        }
    }

    @Override
    public void onExpire(RuleContext ctx) {
        for (ServerPlayer player : ctx.players()) {
            if (!affected.contains(player.getUUID())) {
                continue;
            }
            for (Spec spec : specs) {
                player.removeEffect(spec.effect());
            }
        }
        affected.clear();
    }
}
