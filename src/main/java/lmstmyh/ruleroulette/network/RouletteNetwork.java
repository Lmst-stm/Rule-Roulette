package lmstmyh.ruleroulette.network;

import lmstmyh.ruleroulette.RuleRoulette;
import lmstmyh.ruleroulette.core.RouletteManager;
import lmstmyh.ruleroulette.core.RouletteStatus;
import lmstmyh.ruleroulette.core.Rule;
import lmstmyh.ruleroulette.core.RuleRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.ArrayList;
import java.util.List;

/** Small network channel used only by the optional client UI. */
public final class RouletteNetwork {

    private static final String PROTOCOL = "2";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(RuleRoulette.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private RouletteNetwork() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, SyncPacket.class,
                SyncPacket::encode, SyncPacket::decode, SyncPacket::handle);
        CHANNEL.registerMessage(id++, SpinRequestPacket.class,
                SpinRequestPacket::encode, SpinRequestPacket::decode, SpinRequestPacket::handle);
        CHANNEL.registerMessage(id++, OpenUiPacket.class,
                OpenUiPacket::encode, OpenUiPacket::decode, OpenUiPacket::handle);
        CHANNEL.registerMessage(id, RequestUiPacket.class,
                RequestUiPacket::encode, RequestUiPacket::decode, RequestUiPacket::handle);
    }

    public static SyncPacket buildSync() {
        RouletteManager manager = RouletteManager.get();
        if (manager == null) {
            return new SyncPacket(false, "standard", "interval", null, 0, 0, 0L,
                    List.of(), List.of());
        }
        RouletteStatus status = manager.status();
        List<RuleEntry> pool = new ArrayList<>();
        for (Rule rule : RuleRegistry.all()) {
            if (!RouletteManager.isDisabled(rule)) {
                pool.add(new RuleEntry(rule.id(), rule.tier().name()));
            }
        }
        ResourceLocation current = status.currentRule() == null ? null : status.currentRule().id();
        return new SyncPacket(status.running(), status.preset().id(), status.mode().id(),
                current, status.ticksRemaining(), status.round(), status.seed(),
                pool, manager.state().history());
    }

    public static void syncTo(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), buildSync());
    }

    public static void syncAll(MinecraftServer server) {
        if (server == null) {
            return;
        }
        CHANNEL.send(PacketDistributor.ALL.noArg(), buildSync());
    }

    public static void openUi(ServerPlayer player) {
        syncTo(player);
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenUiPacket());
    }
}
