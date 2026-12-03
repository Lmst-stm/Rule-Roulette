package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.RuleRoulette;
import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.Rule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleTier;
import lmstmyh.ruleroulette.core.RouletteManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

/** Buffs every newly spawned mob: health / damage / speed / invisibility. */
public final class MobBuffRule extends AbstractRule {

    private final double healthMultiplier;
    private final double damageMultiplier;
    private final double speedMultiplier;
    private final boolean invisible;

    public MobBuffRule(String path, RuleCategory category, RuleTier tier, int weight, int seconds,
                       double healthMultiplier, double damageMultiplier,
                       double speedMultiplier, boolean invisible) {
        super(path, category, tier, weight, seconds);
        this.healthMultiplier = healthMultiplier;
        this.damageMultiplier = damageMultiplier;
        this.speedMultiplier = speedMultiplier;
        this.invisible = invisible;
    }

    private UUID modifierId(String suffix) {
        return UUID.nameUUIDFromBytes(("ruleroulette:" + id().getPath() + ":" + suffix).getBytes());
    }

    public void applyTo(Mob mob) {
        if (healthMultiplier != 1.0D) {
            mob.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(
                    new AttributeModifier(modifierId("health"), "ruleroulette:health", healthMultiplier - 1.0D,
                            AttributeModifier.Operation.MULTIPLY_TOTAL));
            mob.setHealth(mob.getMaxHealth());
        }
        if (damageMultiplier != 1.0D && mob.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            mob.getAttribute(Attributes.ATTACK_DAMAGE).addPermanentModifier(
                    new AttributeModifier(modifierId("damage"), "ruleroulette:damage", damageMultiplier - 1.0D,
                            AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
        if (speedMultiplier != 1.0D && mob.getAttribute(Attributes.MOVEMENT_SPEED) != null) {
            mob.getAttribute(Attributes.MOVEMENT_SPEED).addPermanentModifier(
                    new AttributeModifier(modifierId("speed"), "ruleroulette:speed", speedMultiplier - 1.0D,
                            AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
        if (invisible) {
            mob.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 20 * 600, 0, false, false, false));
        }
    }

    @Mod.EventBusSubscriber(modid = RuleRoulette.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class Handler {

        private Handler() {
        }

        @SubscribeEvent
        public static void onSpecialSpawn(LivingSpawnEvent.SpecialSpawn event) {
            if (RouletteManager.activeRulesSnapshot().isEmpty()) {
                return;
            }
            if (!(event.getEntity() instanceof Mob mob)) {
                return;
            }
            for (Rule rule : RouletteManager.activeRulesSnapshot()) {
                if (rule instanceof MobBuffRule buff) {
                    buff.applyTo(mob);
                }
            }
        }
    }
}
