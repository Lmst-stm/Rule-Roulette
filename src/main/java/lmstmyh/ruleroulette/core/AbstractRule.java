package lmstmyh.ruleroulette.core;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Boilerplate-free base for built-in rules. */
public abstract class AbstractRule implements Rule {

    private final ResourceLocation id;
    private final RuleCategory category;
    private final RuleTier tier;
    private final int weight;
    private final int durationTicks;
    private final Component title;
    private final Component subtitle;

    protected AbstractRule(String path, RuleCategory category, RuleTier tier,
                           int weight, int durationSeconds) {
        this.id = ResourceLocation.fromNamespaceAndPath("ruleroulette", path);
        this.category = category;
        this.tier = tier;
        this.weight = weight;
        this.durationTicks = durationSeconds * 20;
        String key = "rule.ruleroulette." + path;
        this.title = Component.translatable(key + ".title");
        this.subtitle = Component.translatable(key + ".desc");
    }

    @Override
    public ResourceLocation id() {
        return id;
    }

    @Override
    public RuleCategory category() {
        return category;
    }

    @Override
    public RuleTier tier() {
        return tier;
    }

    @Override
    public int defaultWeight() {
        return weight;
    }

    @Override
    public int defaultDurationTicks() {
        return durationTicks;
    }

    @Override
    public void onApply(RuleContext ctx) {
    }

    @Override
    public void onExpire(RuleContext ctx) {
    }

    @Override
    public Component title() {
        return title;
    }

    @Override
    public Component subtitle() {
        return subtitle;
    }
}
