package lmstmyh.ruleroulette;

import com.mojang.logging.LogUtils;
import lmstmyh.ruleroulette.command.RouletteCommand;
import lmstmyh.ruleroulette.config.RRConfig;
import lmstmyh.ruleroulette.core.RouletteManager;
import lmstmyh.ruleroulette.core.Rules;
import lmstmyh.ruleroulette.network.RouletteNetwork;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.slf4j.Logger;

/**
 * Rule Roulette: every N minutes the server draws a random world rule.
 * Zero UI, zero client requirement, server-authoritative.
 */
@Mod(RuleRoulette.MODID)
public final class RuleRoulette {

    public static final String MODID = "ruleroulette";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RuleRoulette() {
        Rules.bootstrap();
        RouletteNetwork.register();
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> lmstmyh.ruleroulette.client.ClientSetup::init);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, RRConfig.SPEC);
        MinecraftForge.EVENT_BUS.register(this);
        LOGGER.info("[RuleRoulette] loaded");
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        RouletteCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        RouletteManager.attach(event.getServer());
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        RouletteManager.detach();
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            RouletteManager.tickServer();
        }
    }
}
