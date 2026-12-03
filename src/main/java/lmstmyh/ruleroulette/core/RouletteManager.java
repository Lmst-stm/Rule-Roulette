package lmstmyh.ruleroulette.core;

import lmstmyh.ruleroulette.RuleRoulette;
import lmstmyh.ruleroulette.config.RRConfig;
import lmstmyh.ruleroulette.util.SpawnBudget;
import lmstmyh.ruleroulette.util.TpsGuard;
import lmstmyh.ruleroulette.util.WeightedPicker;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Per-server roulette state machine. One instance per running server.
 * All methods run on the server thread.
 */
public final class RouletteManager {

    private static final int HISTORY_LIMIT = 32;
    private static final int RECENT_COOLDOWN = 3;

    @Nullable
    private static RouletteManager instance;

    private final MinecraftServer server;
    private final RouletteState state;

    private final TpsGuard tpsGuard = new TpsGuard(RRConfig.TPS_GUARD_MSPT.get(), 200);
    private final SpawnBudget spawnBudget = new SpawnBudget(RRConfig.MAX_SPAWNED_ENTITIES.get());

    private RouletteManager(MinecraftServer server, RouletteState state) {
        this.server = server;
        this.state = state;
    }

    public static void attach(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        SavedData data = overworld.getDataStorage()
                .computeIfAbsent(new SavedData.Factory<>(RouletteState::new, RouletteState::load, DataFixTypes.LEVEL),
                        RouletteState.DATA_NAME);
        instance = new RouletteManager(server, (RouletteState) data);
        RuleRoulette.LOGGER.info("[RuleRoulette] state attached, rules={}", RuleRegistry.size());
    }

    public static void detach() {
        instance = null;
    }

    @Nullable
    public static RouletteManager get() {
        return instance;
    }

    public static void tickServer() {
        if (instance != null) {
            instance.tick();
        }
    }

    public static List<Rule> activeRulesSnapshot() {
        RouletteManager manager = instance;
        if (manager == null || !manager.state.enabled) {
            return List.of();
        }
        List<Rule> active = new ArrayList<>();
        for (RuleInstance running : manager.state.active) {
            RuleRegistry.get(running.id()).ifPresent(active::add);
        }
        return active;
    }

    public static boolean isRuleActive(ResourceLocation id) {
        RouletteManager manager = instance;
        if (manager == null || !manager.state.enabled) {
            return false;
        }
        for (RuleInstance running : manager.state.active) {
            if (running.id().equals(id)) {
                return true;
            }
        }
        return false;
    }

    public RouletteState state() {
        return state;
    }

    public MinecraftServer server() {
        return server;
    }

    public void tick() {
        if (!state.enabled) {
            return;
        }
        long now = server.getTickCount();
        if (tpsGuard.sample(averageTickMillis())) {
            stop();
            tpsGuard.reset();
            server.getPlayerList().broadcastSystemMessage(
                    net.minecraft.network.chat.Component.literal("[规则轮盘] 服务器负载过高，已自动停止"),
                    false);
            return;
        }

        expireDue(now);

        for (RuleInstance running : List.copyOf(state.active)) {
            RuleRegistry.get(running.id()).ifPresent(rule -> safely(rule, () -> rule.onTick(context(running))));
        }

        if (state.ticksRemaining > 0) {
            state.ticksRemaining--;
        }
        if (state.lockTicks > 0) {
            state.lockTicks--;
            if (state.lockTicks == 0) {
                state.lockedRule = null;
            }
        }

        if (state.active.isEmpty() && state.ticksRemaining <= 0 && state.mode != RouletteMode.MANUAL) {
            drawAndApply(null);
        }

        if (now % 20 == 0) {
            if (RRConfig.ANNOUNCE_ACTIONBAR.get()) {
                updateActionBar();
            }
            state.setDirty();
        }
    }

    public void start(RoulettePreset preset) {
        expireAll();
        state.enabled = true;
        state.preset = preset;
        state.mode = RRConfig.MODE.get();
        state.intervalSeconds = preset.intervalSeconds();
        state.ticksRemaining = intervalTicks();
        if (state.seed == 0L) {
            state.seed = server.overworld().getRandom().nextLong();
        }
        state.setDirty();
    }

    public void stop() {
        expireAll();
        state.enabled = false;
        state.ticksRemaining = 0;
        state.setDirty();
    }

    /** Draw now. Returns the rule that was applied, or null when the pool is empty. */
    @Nullable
    public Rule drawAndApply(@Nullable ResourceLocation forced) {
        Rule rule;
        if (forced != null) {
            rule = RuleRegistry.get(forced).orElse(null);
            if (rule == null || isDisabled(rule)) {
                return null;
            }
            expireAll();
        } else {
            rule = pickRule();
            if (rule == null) {
                return null;
            }
            expireAll();
        }

        long now = server.getTickCount();
        RuleInstance running = new RuleInstance(rule.id(), now, now + rule.defaultDurationTicks());
        RuleContext context = context(running);
        boolean applied = safely(rule, () -> rule.onApply(context));
        if (!applied) {
            return null;
        }

        spawnBudget.reset();
        if (state.lockedRule != null && state.lockedRule.equals(rule.id().toString())) {
            state.lockedRule = null;
            state.lockTicks = 0;
        }
        state.active.add(running);
        state.history.add(rule.id());
        while (state.history.size() > HISTORY_LIMIT) {
            state.history.remove(0);
        }
        state.round++;
        state.ticksRemaining = intervalTicks();
        state.setDirty();

        Announcer.announceRule(server, rule, state.ticksRemaining);
        RuleRoulette.LOGGER.info("[RuleRoulette] round {} -> {} ({})",
                state.round, rule.id(), rule.category());
        return rule;
    }

    @Nullable
    private Rule pickRule() {
        Set<ResourceLocation> activeIds = new HashSet<>();
        for (RuleInstance running : state.active) {
            activeIds.add(running.id());
        }
        Set<ResourceLocation> blocked = new HashSet<>(activeIds);
        List<ResourceLocation> history = state.history;
        int from = Math.max(0, history.size() - RECENT_COOLDOWN);
        for (int i = from; i < history.size(); i++) {
            blocked.add(history.get(i));
        }

        List<Rule> candidates = new ArrayList<>();
        for (Rule rule : RuleRegistry.all()) {
            if (blocked.contains(rule.id())) {
                continue;
            }
            if (conflictsWithActive(rule, activeIds)) {
                continue;
            }
            if (weightOf(rule) <= 0) {
                continue;
            }
            if (RRConfig.DISABLED_RULES.get().contains(rule.id().toString())) {
                continue;
            }
            candidates.add(rule);
        }
        if (candidates.isEmpty()) {
            for (Rule rule : RuleRegistry.all()) {
                if (!activeIds.contains(rule.id()) && weightOf(rule) > 0) {
                    candidates.add(rule);
                }
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }
        if (state.lockedRule != null && state.lockTicks > 0) {
            Rule locked = RuleRegistry.get(ResourceLocation.tryParse(state.lockedRule)).orElse(null);
            if (locked != null && !activeIds.contains(locked.id())) {
                return locked;
            }
        }
        long seed = state.seed ^ (state.round * 0x9E3779B97F4A7C15L);
        RandomSource random = RandomSource.create(seed);
        return WeightedPicker.pick(candidates, this::weightOf, random::nextInt).orElse(null);
    }

    private double averageTickMillis() {
        long[] times = server.tickTimesNanos;
        long sum = 0L;
        int count = 0;
        for (long time : times) {
            if (time > 0L) {
                sum += time;
                count++;
            }
        }
        return count == 0 ? 0.0D : (sum / (double) count) / 1_000_000.0D;
    }

    public boolean consumeSpawnBudget(int amount) {
        return spawnBudget.tryConsume(amount);
    }

    private boolean conflictsWithActive(Rule rule, Set<ResourceLocation> activeIds) {
        for (ResourceLocation conflict : rule.conflicts()) {
            if (activeIds.contains(conflict)) {
                return true;
            }
        }
        return false;
    }

    private void expireDue(long now) {
        if (state.active.isEmpty()) {
            return;
        }
        List<RuleInstance> expired = new ArrayList<>();
        for (RuleInstance running : state.active) {
            if (running.expired(now)) {
                expired.add(running);
            }
        }
        for (RuleInstance running : expired) {
            RuleRegistry.get(running.id()).ifPresent(rule ->
                    safely(rule, () -> rule.onExpire(context(running))));
            state.active.remove(running);
            state.setDirty();
        }
    }

    private void expireAll() {
        for (RuleInstance running : List.copyOf(state.active)) {
            RuleRegistry.get(running.id()).ifPresent(rule ->
                    safely(rule, () -> rule.onExpire(context(running))));
        }
        state.active.clear();
        state.setDirty();
    }

    private RuleContext context(RuleInstance running) {
        long seed = state.seed ^ running.startTick();
        return new RuleContext(server.overworld(), seed, RandomSource.create(seed),
                List.copyOf(server.getPlayerList().getPlayers()), running);
    }

    private boolean safely(Rule rule, Runnable action) {
        try {
            action.run();
            return true;
        } catch (Exception exception) {
            RuleRoulette.LOGGER.error("[RuleRoulette] rule {} failed", rule.id(), exception);
            return false;
        }
    }

    private int weightOf(Rule rule) {
        double categoryMultiplier = switch (rule.category()) {
            case BUFF -> state.preset.buffMultiplier();
            case DEBUFF -> state.preset.debuffMultiplier();
            case NEUTRAL -> 1.0D;
        };
        double escalation = 1.0D;
        if (state.mode == RouletteMode.ESCALATION && rule.category() == RuleCategory.DEBUFF) {
            escalation = Math.min(3.0D, 1.0D + 0.1D * state.round);
        }
        double tierMultiplier = switch (rule.tier()) {
            case EASY -> 1.2D;
            case NORMAL -> 1.0D;
            case HARD -> 0.75D;
            case CHAOS -> 0.5D;
        };
        return (int) Math.round(rule.defaultWeight() * categoryMultiplier * tierMultiplier * escalation);
    }

    public RouletteStatus status() {
        Rule current = null;
        if (!state.active.isEmpty()) {
            current = RuleRegistry.get(state.active.get(0).id()).orElse(null);
        }
        return new RouletteStatus(state.enabled, state.mode, state.preset, current,
                state.ticksRemaining, state.round, state.seed);
    }

    public int intervalTicks() {
        int seconds = state.intervalSeconds > 0 ? state.intervalSeconds : RRConfig.INTERVAL_SECONDS.get();
        return seconds * 20;
    }

    public static boolean isDisabled(Rule rule) {
        return RRConfig.DISABLED_RULES.get().contains(rule.id().toString());
    }

    public void reset() {
        expireAll();
        state.history.clear();
        state.round = 0;
        state.seed = server.overworld().getRandom().nextLong();
        state.ticksRemaining = intervalTicks();
        state.setDirty();
    }

    public void setSeed(long seed) {
        state.seed = seed;
        state.setDirty();
    }

    public void setIntervalSeconds(int seconds) {
        state.intervalSeconds = Math.max(10, Math.min(3600, seconds));
        if (state.ticksRemaining > state.intervalSeconds * 20) {
            state.ticksRemaining = state.intervalSeconds * 20;
        }
        state.setDirty();
    }

    public boolean lockRule(ResourceLocation id, int seconds) {
        if (RuleRegistry.get(id).isEmpty()) {
            return false;
        }
        state.lockedRule = id.toString();
        state.lockTicks = Math.max(1, seconds) * 20;
        state.setDirty();
        return true;
    }

    public void unlockRule() {
        state.lockedRule = null;
        state.lockTicks = 0;
        state.setDirty();
    }

    public void updateActionBar() {
        RouletteStatus status = status();
        if (!status.running()) {
            return;
        }
        Component text;
        if (status.currentRule() == null) {
            text = Component.literal("规则轮盘 · 等待抽取").withStyle(ChatFormatting.GOLD);
        } else {
            ChatFormatting color = switch (status.currentRule().category()) {
                case BUFF -> ChatFormatting.GREEN;
                case DEBUFF -> ChatFormatting.RED;
                case NEUTRAL -> ChatFormatting.YELLOW;
            };
            text = Component.literal("◈ ").withStyle(ChatFormatting.GOLD)
                    .append(status.currentRule().title().copy().withStyle(color))
                    .append(Component.literal("  剩余 " + formatTime(status.ticksRemaining()))
                            .withStyle(ChatFormatting.GRAY));
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Announcer.actionBar(player, text);
        }
    }

    public List<ServerPlayer> players() {
        return List.copyOf(server.getPlayerList().getPlayers());
    }

    public static String formatTime(int ticks) {
        int seconds = Math.max(0, ticks / 20);
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }
}
