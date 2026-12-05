package lmstmyh.ruleroulette.client;

import lmstmyh.ruleroulette.network.SyncPacket;

import java.util.List;

/** Last state received from the server. */
public final class RouletteClientState {

    private static SyncPacket last = new SyncPacket(false, "standard", "interval",
            null, 0, 0, 0L, List.of(), List.of());

    private RouletteClientState() {
    }

    public static void update(SyncPacket packet) {
        last = packet;
    }

    public static SyncPacket last() {
        return last;
    }
}
