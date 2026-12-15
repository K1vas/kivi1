package dev.kivi.client.module;

import dev.kivi.client.module.impl.AutoSprint;
import dev.kivi.client.module.impl.EntityGlow;
import dev.kivi.client.module.impl.Flight;
import dev.kivi.client.module.impl.Fullbright;
import dev.kivi.client.module.impl.InfoHud;
import dev.kivi.client.module.impl.ModuleList;
import dev.kivi.client.module.impl.NameTags;
import dev.kivi.client.module.impl.Speed;
import dev.kivi.client.module.impl.Watermark;
import dev.kivi.client.module.impl.Zoom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private static final ModuleManager INSTANCE = new ModuleManager();

    private final List<Module> modules = new ArrayList<>();

    private ModuleManager() {
    }

    public static ModuleManager get() {
        return INSTANCE;
    }

    /** Registers every module. The registration order is the order shown in the ClickGUI. */
    public void init() {
        if (!modules.isEmpty()) {
            return;
        }
        // Movement
        modules.add(new AutoSprint());
        modules.add(new Flight());
        modules.add(new Speed());
        // Render
        modules.add(new Fullbright());
        modules.add(new Zoom());
        modules.add(new EntityGlow());
        modules.add(new NameTags());
        // HUD
        modules.add(new Watermark());
        modules.add(new InfoHud());
        modules.add(new ModuleList());
    }

    public List<Module> all() {
        return Collections.unmodifiableList(modules);
    }

    public List<Module> byCategory(Category category) {
        List<Module> result = new ArrayList<>();
        for (Module m : modules) {
            if (m.getCategory() == category) {
                result.add(m);
            }
        }
        return result;
    }

    public void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) {
            return;
        }
        long window = mc.getWindow().getHandle();
        for (Module m : modules) {
            // Key binds only react while no screen is open.
            if (m.getKey() > 0 && mc.currentScreen == null) {
                boolean down = GLFW.glfwGetKey(window, m.getKey()) == GLFW.GLFW_PRESS;
                if (down && !m.keyWasDown) {
                    m.toggle();
                }
                m.keyWasDown = down;
            } else {
                m.keyWasDown = false;
            }

            if (!m.isEnabled()) {
                continue;
            }
            if (!m.isAllowedHere()) {
                // For example: a singleplayer-only module after joining a server.
                m.setEnabled(false);
                continue;
            }
            m.onTick();
        }
    }

    public void renderHud(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) {
            return;
        }
        for (Module m : modules) {
            if (m.isEnabled()) {
                m.onHudRender(context);
            }
        }
    }

    public void shutdown() {
        for (Module m : modules) {
            m.onShutdown();
        }
    }
}
