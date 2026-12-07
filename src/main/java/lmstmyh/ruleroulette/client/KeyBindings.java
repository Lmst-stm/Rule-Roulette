package lmstmyh.ruleroulette.client;

import com.mojang.blaze3d.platform.InputConstants;
import lmstmyh.ruleroulette.RuleRoulette;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/** Client key that opens the roulette screen. */
@Mod.EventBusSubscriber(modid = RuleRoulette.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class KeyBindings {

    public static final KeyMapping OPEN_UI = new KeyMapping(
            "key.ruleroulette.open_ui",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.ruleroulette");

    private KeyBindings() {
    }

    @SubscribeEvent
    public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_UI);
    }
}
