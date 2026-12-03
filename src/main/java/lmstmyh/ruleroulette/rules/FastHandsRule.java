package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.RuleRoulette;
import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleContext;
import lmstmyh.ruleroulette.core.RuleTier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Haste II + Speed I for the duration. */
public final class FastHandsRule extends AbstractRule {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(RuleRoulette.MODID, "fast_hands");

    private final Set<UUID> affected = new HashSet<>();

    public FastHandsRule() {
        super("fast_hands", RuleCategory.BUFF, RuleTier.EASY, 10, 120);
    }

    @Override
    public void onApply(RuleContext ctx) {
        int duration = defaultDurationTicks();
        for (ServerPlayer player : ctx.players()) {
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, duration, 1, false, false, false));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration, 0, false, false, false));
            affected.add(player.getUUID());
        }
    }

    @Override
    public void onExpire(RuleContext ctx) {
        for (ServerPlayer player : ctx.players()) {
            if (!affected.contains(player.getUUID())) {
                continue;
            }
            player.removeEffect(MobEffects.DIG_SPEED);
            player.removeEffect(MobEffects.MOVEMENT_SPEED);
        }
        affected.clear();
    }
}
