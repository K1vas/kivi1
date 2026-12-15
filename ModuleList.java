package dev.kivi.client.module.impl;

import dev.kivi.client.module.Category;
import dev.kivi.client.module.Module;
import dev.kivi.client.module.ModuleManager;
import dev.kivi.client.ui.HudRenderer;
import dev.kivi.client.ui.Theme;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Shows the enabled modules on the right edge of the screen, longest name first. */
public class ModuleList extends Module {
    public ModuleList() {
        super("ModuleList", "List of enabled modules", Category.HUD, false);
        loadEnabled(true);
    }

    @Override
    public void onHudRender(DrawContext context) {
        TextRenderer tr = mc().textRenderer;
        List<Module> active = new ArrayList<>();
        for (Module module : ModuleManager.get().all()) {
            if (module.isEnabled() && module.getCategory() != Category.HUD) {
                active.add(module);
            }
        }
        active.sort(Comparator.comparingInt((Module m) -> tr.getWidth(m.getName())).reversed());

        int right = mc().getWindow().getScaledWidth() - 4;
        int y = 4;
        for (Module module : active) {
            HudRenderer.labelRight(context, module.getName(), right, y, Theme.ACCENT);
            y += HudRenderer.LABEL_HEIGHT + 1;
        }
    }
}
