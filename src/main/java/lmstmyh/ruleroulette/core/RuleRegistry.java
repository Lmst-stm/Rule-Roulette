package lmstmyh.ruleroulette.core;

import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Built-in rule registry. Rules register themselves once, at mod construction. */
public final class RuleRegistry {

    private static final Map<ResourceLocation, Rule> RULES = new LinkedHashMap<>();

    private RuleRegistry() {
    }

    public static void register(Rule rule) {
        Rule previous = RULES.putIfAbsent(rule.id(), rule);
        if (previous != null) {
            throw new IllegalStateException("Duplicate rule id: " + rule.id());
        }
    }

    public static Optional<Rule> get(ResourceLocation id) {
        return Optional.ofNullable(RULES.get(id));
    }

    public static Collection<Rule> all() {
        return RULES.values();
    }

    public static int size() {
        return RULES.size();
    }

    public static boolean isEmpty() {
        return RULES.isEmpty();
    }
}
