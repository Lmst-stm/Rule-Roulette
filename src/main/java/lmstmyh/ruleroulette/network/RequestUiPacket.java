package lmstmyh.ruleroulette.network;

import lmstmyh.ruleroulette.core.RouletteManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client asks the server to open the roulette screen. */
public record RequestUiPacket() {

    public void encode(FriendlyByteBuf buf) {
    }

    public static RequestUiPacket decode(FriendlyByteBuf buf) {
        return new RequestUiPacket();
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player != null && RouletteManager.get() != null) {
                RouletteNetwork.openUi(player);
            }
        });
        ctx.setPacketHandled(true);
    }
}
