package lmstmyh.ruleroulette.client;

import lmstmyh.ruleroulette.network.SyncPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

import java.util.List;

/**
 * Development-only entry point for checking the roulette screen without a server.
 * Enabled by the RULERoulette_UITEST environment variable.
 */
public final class ClientSetup {

    private static boolean opened;

    private ClientSetup() {
    }

    public static void init() {
        if (System.getenv("RULERoulette_UITEST") == null) {
            return;
        }
        MinecraftForge.EVENT_BUS.addListener(ClientSetup::onClientTick);
    }

    private static int ticks;

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || opened) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen == null) {
            return;
        }
        if (++ticks < 100) {
            return;
        }
        opened = true;
        RouletteClientState.update(mockState());
        minecraft.setScreen(new RouletteScreen());
    }

    private static SyncPacket mockState() {
        List<ResourceLocation> pool = List.of(
                id("drop_x2"), id("drop_x5"), id("xp_x2"), id("fast_hands"),
                id("night_vision"), id("item_rain"), id("mob_swarm"), id("eternal_night"),
                id("world_shrink"), id("lava_rise"), id("inventory_shuffle"), id("one_heart"));
        List<ResourceLocation> history = List.of(
                id("xp_x2"), id("hunger_drain"), id("drop_x2"), id("fast_hands"),
                id("mob_swarm"));
        return new SyncPacket(true, "standard", "interval", id("drop_x5"),
                167, 7, 123456789L, pool, history);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("ruleroulette", path);
    }
}
