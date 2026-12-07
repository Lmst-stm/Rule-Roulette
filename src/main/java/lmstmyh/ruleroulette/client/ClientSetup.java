package lmstmyh.ruleroulette.client;

import lmstmyh.ruleroulette.network.RequestUiPacket;
import lmstmyh.ruleroulette.network.RouletteNetwork;
import lmstmyh.ruleroulette.network.RuleEntry;
import lmstmyh.ruleroulette.network.SyncPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

import java.util.List;

/** Client setup: key bind, plus an optional development hook for the screen. */
public final class ClientSetup {

    private static boolean opened;
    private static int ticks;

    private ClientSetup() {
    }

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(ClientSetup::onKeyTick);
        if (System.getenv("RULERoulette_UITEST") != null) {
            MinecraftForge.EVENT_BUS.addListener(ClientSetup::onUiTestTick);
        }
    }

    private static void onKeyTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) {
            return;
        }
        if (KeyBindings.OPEN_UI.consumeClick()) {
            RouletteNetwork.CHANNEL.sendToServer(new RequestUiPacket());
        }
    }

    private static void onUiTestTick(TickEvent.ClientTickEvent event) {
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
        List<RuleEntry> pool = List.of(
                entry("drop_x2", "EASY"), entry("drop_x5", "NORMAL"), entry("xp_x2", "EASY"),
                entry("fast_hands", "EASY"), entry("night_vision", "EASY"), entry("item_rain", "NORMAL"),
                entry("mob_swarm", "HARD"), entry("eternal_night", "HARD"), entry("world_shrink", "HARD"),
                entry("lava_rise", "HARD"), entry("inventory_shuffle", "CHAOS"), entry("one_heart", "CHAOS"));
        List<ResourceLocation> history = List.of(
                id("xp_x2"), id("hunger_drain"), id("drop_x2"), id("fast_hands"), id("mob_swarm"));
        return new SyncPacket(true, "standard", "interval", id("drop_x5"),
                167, 7, 123456789L, pool, history);
    }

    private static RuleEntry entry(String path, String tier) {
        return new RuleEntry(id(path), tier);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("ruleroulette", path);
    }
}
