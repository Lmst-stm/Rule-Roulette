package lmstmyh.ruleroulette.network;

import lmstmyh.ruleroulette.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Server to client snapshot of the roulette state. */
public record SyncPacket(boolean enabled, String preset, String mode,
                         ResourceLocation current, int remaining, int round, long seed,
                         List<ResourceLocation> pool, List<ResourceLocation> history) {

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(enabled);
        buf.writeUtf(preset);
        buf.writeUtf(mode);
        buf.writeBoolean(current != null);
        if (current != null) {
            buf.writeResourceLocation(current);
        }
        buf.writeVarInt(remaining);
        buf.writeVarInt(round);
        buf.writeLong(seed);
        buf.writeVarInt(pool.size());
        for (ResourceLocation id : pool) {
            buf.writeResourceLocation(id);
        }
        buf.writeVarInt(history.size());
        for (ResourceLocation id : history) {
            buf.writeResourceLocation(id);
        }
    }

    public static SyncPacket decode(FriendlyByteBuf buf) {
        boolean enabled = buf.readBoolean();
        String preset = buf.readUtf();
        String mode = buf.readUtf();
        ResourceLocation current = buf.readBoolean() ? buf.readResourceLocation() : null;
        int remaining = buf.readVarInt();
        int round = buf.readVarInt();
        long seed = buf.readLong();
        int poolSize = buf.readVarInt();
        List<ResourceLocation> pool = new ArrayList<>(poolSize);
        for (int i = 0; i < poolSize; i++) {
            pool.add(buf.readResourceLocation());
        }
        int historySize = buf.readVarInt();
        List<ResourceLocation> history = new ArrayList<>(historySize);
        for (int i = 0; i < historySize; i++) {
            history.add(buf.readResourceLocation());
        }
        return new SyncPacket(enabled, preset, mode, current, remaining, round, seed, pool, history);
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandler.handleSync(this)));
        ctx.setPacketHandled(true);
    }
}
