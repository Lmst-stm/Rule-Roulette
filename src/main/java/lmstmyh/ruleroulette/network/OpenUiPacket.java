package lmstmyh.ruleroulette.network;

import lmstmyh.ruleroulette.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server tells the client to open the roulette screen. */
public record OpenUiPacket() {

    public void encode(FriendlyByteBuf buf) {
    }

    public static OpenUiPacket decode(FriendlyByteBuf buf) {
        return new OpenUiPacket();
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> ClientPacketHandler::openScreen));
        ctx.setPacketHandled(true);
    }
}
