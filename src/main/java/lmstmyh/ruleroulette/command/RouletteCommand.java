package lmstmyh.ruleroulette.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import lmstmyh.ruleroulette.core.RouletteManager;
import lmstmyh.ruleroulette.network.RouletteNetwork;
import lmstmyh.ruleroulette.core.RoulettePreset;
import lmstmyh.ruleroulette.core.RouletteStatus;
import lmstmyh.ruleroulette.core.Rule;
import lmstmyh.ruleroulette.core.RuleRegistry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** /roulette ... command tree. */
public final class RouletteCommand {

    private RouletteCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("roulette")
                .then(Commands.literal("status").executes(RouletteCommand::status))
                .then(Commands.literal("start")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> start(context, null))
                        .then(Commands.argument("preset", StringArgumentType.word())
                                .suggests((context, builder) ->
                                        SharedSuggestionProvider.suggest(RoulettePreset.ids(), builder))
                                .executes(context -> start(context, StringArgumentType.getString(context, "preset")))))
                .then(Commands.literal("stop")
                        .requires(source -> source.hasPermission(2))
                        .executes(RouletteCommand::stop))
                .then(Commands.literal("spin")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> spin(context, null))
                        .then(Commands.argument("rule", ResourceLocationArgument.id())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                        RuleRegistry.all().stream().map(rule -> rule.id().toString()).toList(),
                                        builder))
                                .executes(context -> spin(context,
                                        ResourceLocationArgument.getId(context, "rule")))))
                .then(Commands.literal("skip")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> spin(context, null)))
                .then(Commands.literal("lock")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("rule", ResourceLocationArgument.id())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                        RuleRegistry.all().stream().map(rule -> rule.id().toString()).toList(),
                                        builder))
                                .executes(context -> lock(context, 300))
                                .then(Commands.argument("seconds", IntegerArgumentType.integer(5, 3600))
                                        .executes(context -> lock(context,
                                                IntegerArgumentType.getInteger(context, "seconds"))))))
                .then(Commands.literal("reset")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> {
                            RouletteManager manager = RouletteManager.get();
                            if (manager == null) {
                                context.getSource().sendFailure(
                                        Component.translatable("command.ruleroulette.status.none"));
                                return 0;
                            }
                            manager.reset();
                            context.getSource().sendSuccess(
                                    () -> Component.translatable("command.ruleroulette.reset.ok"), false);
                            return 1;
                        }))
                .then(Commands.literal("seed")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("seed", com.mojang.brigadier.arguments.LongArgumentType.longArg())
                                .executes(context -> {
                                    RouletteManager manager = RouletteManager.get();
                                    if (manager == null) {
                                        context.getSource().sendFailure(
                                                Component.translatable("command.ruleroulette.status.none"));
                                        return 0;
                                    }
                                    long seed = com.mojang.brigadier.arguments.LongArgumentType
                                            .getLong(context, "seed");
                                    manager.setSeed(seed);
                                    context.getSource().sendSuccess(() -> Component.translatable(
                                            "command.ruleroulette.seed.ok", seed), false);
                                    return 1;
                                })))
                .then(Commands.literal("interval")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("seconds", IntegerArgumentType.integer(10, 3600))
                                .executes(context -> {
                                    RouletteManager manager = RouletteManager.get();
                                    if (manager == null) {
                                        context.getSource().sendFailure(
                                                Component.translatable("command.ruleroulette.status.none"));
                                        return 0;
                                    }
                                    int seconds = IntegerArgumentType.getInteger(context, "seconds");
                                    manager.setIntervalSeconds(seconds);
                                    context.getSource().sendSuccess(() -> Component.translatable(
                                            "command.ruleroulette.interval.ok", seconds), false);
                                    return 1;
                                })))
                .then(Commands.literal("unlock")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> {
                            RouletteManager manager = RouletteManager.get();
                            if (manager != null) {
                                manager.unlockRule();
                            }
                            context.getSource().sendSuccess(
                                    () -> Component.translatable("command.ruleroulette.unlock.ok"), false);
                            return 1;
                        }))
                .then(Commands.literal("list")
                        .requires(source -> source.hasPermission(2))
                        .executes(RouletteCommand::list))
                .then(Commands.literal("ui")
                        .executes(context -> {
                            net.minecraft.server.level.ServerPlayer player =
                                    context.getSource().getPlayerOrException();
                            RouletteNetwork.openUi(player);
                            return 1;
                        }))
                .then(Commands.literal("history")
                        .requires(source -> source.hasPermission(2))
                        .executes(RouletteCommand::history)));
    }

    private static int status(CommandContext<CommandSourceStack> context) {
        RouletteManager manager = RouletteManager.get();
        if (manager == null) {
            context.getSource().sendSuccess(
                    () -> Component.translatable("command.ruleroulette.status.none"), false);
            return 0;
        }
        RouletteStatus status = manager.status();
        if (!status.running()) {
            context.getSource().sendSuccess(
                    () -> Component.translatable("command.ruleroulette.status.none"), false);
            return 1;
        }
        String ruleName = status.currentRule() == null ? "-" : status.currentRule().title().getString();
        String remaining = RouletteManager.formatTime(status.ticksRemaining());
        context.getSource().sendSuccess(() -> Component.translatable(
                "command.ruleroulette.status.running",
                ruleName, status.preset().id(), remaining), false);
        context.getSource().sendSuccess(() -> Component.literal(
                "seed " + status.seed() + " · round " + status.round()), false);
        return 1;
    }

    private static int start(CommandContext<CommandSourceStack> context, String presetId) {
        RouletteManager manager = RouletteManager.get();
        if (manager == null) {
            context.getSource().sendFailure(Component.translatable("command.ruleroulette.status.none"));
            return 0;
        }
        RoulettePreset preset = RoulettePreset.byId(presetId);
        manager.start(preset);
        context.getSource().sendSuccess(
                () -> Component.translatable("command.ruleroulette.start.ok", preset.id()), false);
        return 1;
    }

    private static int lock(CommandContext<CommandSourceStack> context, int seconds) {
        RouletteManager manager = RouletteManager.get();
        if (manager == null) {
            context.getSource().sendFailure(Component.translatable("command.ruleroulette.status.none"));
            return 0;
        }
        ResourceLocation id = ResourceLocationArgument.getId(context, "rule");
        if (!manager.lockRule(id, seconds)) {
            context.getSource().sendFailure(
                    Component.translatable("command.ruleroulette.rule.unknown", id.toString()));
            return 0;
        }
        context.getSource().sendSuccess(() -> Component.translatable(
                "command.ruleroulette.lock.ok", id.toString(), seconds), false);
        return 1;
    }

    private static int stop(CommandContext<CommandSourceStack> context) {
        RouletteManager manager = RouletteManager.get();
        if (manager == null) {
            context.getSource().sendFailure(Component.translatable("command.ruleroulette.status.none"));
            return 0;
        }
        manager.stop();
        context.getSource().sendSuccess(
                () -> Component.translatable("command.ruleroulette.stop.ok"), false);
        return 1;
    }

    private static int spin(CommandContext<CommandSourceStack> context,
                            @org.jetbrains.annotations.Nullable ResourceLocation forced) {
        RouletteManager manager = RouletteManager.get();
        if (manager == null) {
            context.getSource().sendFailure(Component.translatable("command.ruleroulette.status.none"));
            return 0;
        }
        if (forced != null) {
            Rule forcedRule = RuleRegistry.get(forced).orElse(null);
            if (forcedRule != null && RouletteManager.isDisabled(forcedRule)) {
                context.getSource().sendFailure(
                        Component.translatable("command.ruleroulette.rule.disabled", forced.toString()));
                return 0;
            }
        }
        Rule rule = manager.drawAndApply(forced);
        if (rule == null) {
            context.getSource().sendFailure(Component.translatable("command.ruleroulette.spin.empty"));
            return 0;
        }
        String duration = (rule.defaultDurationTicks() / 20) + "s";
        context.getSource().sendSuccess(
                () -> Component.translatable("command.ruleroulette.spin.ok", rule.title(), duration), false);
        return 1;
    }

    private static int list(CommandContext<CommandSourceStack> context) {
        if (RuleRegistry.isEmpty()) {
            context.getSource().sendSuccess(
                    () -> Component.translatable("command.ruleroulette.list.empty"), false);
            return 0;
        }
        context.getSource().sendSuccess(() -> Component.translatable(
                "command.ruleroulette.list.header", RuleRegistry.size()), false);
        for (Rule rule : RuleRegistry.all()) {
            String line = rule.id() + "  " + rule.title().getString()
                    + "  w=" + rule.defaultWeight()
                    + "  " + (rule.defaultDurationTicks() / 20) + "s"
                    + "  [" + rule.category() + "/" + rule.tier() + "]"
                    + (RouletteManager.isDisabled(rule) ? "  [disabled]" : "");
            context.getSource().sendSuccess(() -> Component.literal(line), false);
        }
        return 1;
    }

    private static int history(CommandContext<CommandSourceStack> context) {
        RouletteManager manager = RouletteManager.get();
        if (manager == null || manager.state().history().isEmpty()) {
            context.getSource().sendSuccess(
                    () -> Component.translatable("command.ruleroulette.history.empty"), false);
            return 0;
        }
        var history = manager.state().history();
        for (int i = 0; i < history.size(); i++) {
            ResourceLocation id = history.get(i);
            String line = (i + 1) + ". " + id;
            context.getSource().sendSuccess(() -> Component.literal(line), false);
        }
        return 1;
    }
}
