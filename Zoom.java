package dev.kivi.client.module.impl;

import dev.kivi.client.module.Category;
import dev.kivi.client.module.Module;
import dev.kivi.client.setting.NumberSetting;
import net.minecraft.client.option.GameOptions;

/**
 * Narrows the field of view. Vanilla limits FOV to 30..110, so 30 is the strongest zoom.
 * Bind a key (middle click on the module) to use it as a quick zoom.
 */
public class Zoom extends Module {
    private final NumberSetting fov = add(new NumberSetting("Zoom FOV", 30, 30, 70, 1));
    private Integer originalFov;

    public Zoom() {
        super("Zoom", "Zooms the camera in", Category.RENDER, false);
    }

    @Override
    public void onTick() {
        GameOptions options = mc().options;
        if (originalFov == null) {
            originalFov = options.getFov().getValue();
        }
        options.getFov().setValue(fov.getInt());
    }

    @Override
    protected void onDisable() {
        restore();
    }

    @Override
    public void onShutdown() {
        restore();
    }

    private void restore() {
        if (originalFov != null) {
            mc().options.getFov().setValue(originalFov);
            originalFov = null;
        }
    }
}
