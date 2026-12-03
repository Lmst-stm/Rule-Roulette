package lmstmyh.ruleroulette.core;

import lmstmyh.ruleroulette.config.RRConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** All player-facing feedback. Vanilla packets only, so clients need no mod. */
public final class Announcer {

    private Announcer() {
    }

    public static void announceRule(MinecraftServer server, Rule rule, int ticksRemaining) {
        if (!RRConfig.ANNOUNCE_TITLE.get()) {
            return;
        }
        Component title = RText.translatable("ruleroulette.announce.title")
                .withStyle(ChatFormatting.GOLD);
        Component subtitle = rule.title().copy()
                .append(RText.literal(" · ").withStyle(ChatFormatting.DARK_GRAY))
                .append(rule.subtitle().copy().withStyle(ChatFormatting.GRAY));

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 20));
            player.connection.send(new ClientboundSetTitleTextPacket(title));
            player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
            if (RRConfig.PLAY_SOUND.get()) {
                boolean good = rule.category() == RuleCategory.BUFF;
                net.minecraft.sounds.SoundEvent sound =
                        good ? SoundEvents.NOTE_BLOCK_PLING : SoundEvents.NOTE_BLOCK_BASS;
                player.playNotifySound(sound,
                        SoundSource.PLAYERS, 1.0F, good ? 1.4F : 0.7F);
            }
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.sendMessage(RText.literal("[轮盘] ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(rule.title().copy().withStyle(colorOf(rule))),
                    net.minecraft.Util.NIL_UUID);
        }
    }

    public static void actionBar(ServerPlayer player, Component text) {
        player.connection.send(new ClientboundSetActionBarTextPacket(text));
    }

    private static ChatFormatting colorOf(Rule rule) {
        return switch (rule.category()) {
            case BUFF -> ChatFormatting.GREEN;
            case DEBUFF -> ChatFormatting.RED;
            case NEUTRAL -> ChatFormatting.YELLOW;
        };
    }
}
