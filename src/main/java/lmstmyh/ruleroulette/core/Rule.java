package lmstmyh.ruleroulette.core;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Set;

/**
 * One reversible world-rule change. The manager owns timing and announcing;
 * a rule only knows how to apply, tick and revert itself.
 */
public interface Rule {

    ResourceLocation id();

    RuleCategory category();

    RuleTier tier();

    int defaultWeight();

    int defaultDurationTicks();

    /** Symmetric conflict list; the registry merges both directions. */
    default Set<ResourceLocation> conflicts() {
        return Set.of();
    }

    void onApply(RuleContext ctx);

    default void onTick(RuleContext ctx) {
    }

    void onExpire(RuleContext ctx);

    Component title();

    Component subtitle();
}
