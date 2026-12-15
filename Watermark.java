package dev.kivi.client.module.impl;

import dev.kivi.client.KiviClient;
import dev.kivi.client.module.Category;
import dev.kivi.client.module.Module;
import dev.kivi.client.setting.BooleanSetting;
import dev.kivi.client.ui.Theme;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public class Watermark extends Module {
    private final BooleanSetting showVersion = add(new BooleanSetting("Show version", true));

    public Watermark() {
        super("Watermark", "KIVI CLIENT logo text in the corner", Category.HUD, false);
        loadEnabled(true);
    }

    @Override
    public void onHudRender(DrawContext context) {
        TextRenderer tr = mc().textRenderer;
        String kivi = "KIVI";
        String client = " CLIENT";
        String version = showVersion.get() ? "  v" + KiviClient.VERSION : "";

        int x = 4;
        int y = 4;
        int w = tr.getWidth(kivi) + tr.getWidth(client) + tr.getWidth(version) + 10;
        context.fill(x, y, x + w, y + 14, Theme.HUD_BG);
        context.fill(x, y, x + 2, y + 14, Theme.ACCENT);
        int tx = x + 6;
        context.drawText(tr, kivi, tx, y + 3, Theme.ACCENT, true);
        tx += tr.getWidth(kivi);
        context.drawText(tr, client, tx, y + 3, Theme.TEXT, true);
        tx += tr.getWidth(client);
        if (!version.isEmpty()) {
            context.drawText(tr, version, tx, y + 3, Theme.TEXT_DIM, true);
        }
    }
}
