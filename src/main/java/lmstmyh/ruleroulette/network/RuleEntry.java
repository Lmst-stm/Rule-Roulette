package lmstmyh.ruleroulette.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** One rule shown in the client reel. */
public record RuleEntry(ResourceLocation id, String tier) {

    public void encode(FriendlyByteBuf buf) {
        buf.writeResourceLocation(id);
        buf.writeUtf(tier);
    }

    public static RuleEntry decode(FriendlyByteBuf buf) {
        return new RuleEntry(buf.readResourceLocation(), buf.readUtf());
    }
}
