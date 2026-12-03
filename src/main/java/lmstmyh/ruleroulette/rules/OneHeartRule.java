package lmstmyh.ruleroulette.rules;

import lmstmyh.ruleroulette.core.AbstractRule;
import lmstmyh.ruleroulette.core.RuleCategory;
import lmstmyh.ruleroulette.core.RuleContext;
import lmstmyh.ruleroulette.core.RuleTier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import net.minecraft.resources.ResourceLocation;

/** Max health drops to two hearts. */
public final class OneHeartRule extends AbstractRule {

    private static final ResourceLocation MODIFIER_ID = ResourceLocation.fromNamespaceAndPath("ruleroulette", "one_heart");

    public OneHeartRule() {
        super("one_heart", RuleCategory.DEBUFF, RuleTier.CHAOS, 4, 120);
    }

    @Override
    public void onApply(RuleContext ctx) {
        for (ServerPlayer player : ctx.players()) {
            AttributeInstance attribute = player.getAttribute(Attributes.MAX_HEALTH);
            if (attribute == null || attribute.getModifier(MODIFIER_ID) != null) {
                continue;
            }
            attribute.addPermanentModifier(new AttributeModifier(MODIFIER_ID,
                    -16.0D, AttributeModifier.Operation.ADD_VALUE));
            player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
        }
    }

    @Override
    public void onExpire(RuleContext ctx) {
        for (ServerPlayer player : ctx.players()) {
            AttributeInstance attribute = player.getAttribute(Attributes.MAX_HEALTH);
            if (attribute != null && attribute.getModifier(MODIFIER_ID) != null) {
                attribute.removeModifier(MODIFIER_ID);
                player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
            }
        }
    }
}
