package lmstmyh.ruleroulette.client;

import lmstmyh.ruleroulette.network.SyncPacket;
import net.minecraft.client.Minecraft;

/** Handles packets on the client side only. */
public final class ClientPacketHandler {

    private ClientPacketHandler() {
    }

    public static void handleSync(SyncPacket packet) {
        RouletteClientState.update(packet);
        if (Minecraft.getInstance().screen instanceof RouletteScreen screen) {
            screen.onSync(packet);
        }
    }

    public static void openScreen() {
        Minecraft.getInstance().setScreen(new RouletteScreen());
    }
}
