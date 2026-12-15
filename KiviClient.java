package dev.kivi.client;

import dev.kivi.client.config.ConfigManager;
import dev.kivi.client.module.ModuleManager;
import dev.kivi.client.ui.ClickGuiScreen;
import dev.kivi.client.ui.TitleOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KiviClient implements ClientModInitializer {
    public static final String MOD_ID = "kivi";
    public static final String NAME = "KIVI CLIENT";
    public static final String VERSION = "2.0.0";
    public static final String MC_VERSION = "1.21.11";
    public static final Logger LOGGER = LoggerFactory.getLogger("KIVI");

    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        ModuleManager modules = ModuleManager.get();
        modules.init();
        ConfigManager.load(modules);

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "general"));
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.kivi.clickgui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClickGuiScreen());
                }
            }
            modules.tick();
        });

        HudElementRegistry.addLast(Identifier.of(MOD_ID, "hud"),
                (context, tickCounter) -> modules.renderHud(context));

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                ScreenEvents.afterRender(screen).register((s, context, mouseX, mouseY, tickDelta) ->
                        TitleOverlay.render(context));
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            ConfigManager.save(modules);
            modules.shutdown();
        });

        LOGGER.info("{} {} loaded for Minecraft {}", NAME, VERSION, MC_VERSION);
    }
}
