package lmstmyh.ruleroulette.network;

import lmstmyh.ruleroulette.core.RouletteManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client asks the server to draw the next rule. */
public record SpinRequestPacket() {

    public void encode(FriendlyByteBuf buf) {
    }

    public static SpinRequestPacket decode(FriendlyByteBuf buf) {
        return new SpinRequestPacket();
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            RouletteManager manager = RouletteManager.get();
            if (manager == null || player == null) {
                return;
            }
            manager.drawAndApply(null);
            RouletteNetwork.syncAll(player.server);
        });
        ctx.setPacketHandled(true);
    }
}
