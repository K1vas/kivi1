package dev.kivi.client.ui;

import dev.kivi.client.KiviClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** Branding drawn on top of the vanilla title screen. */
public final class TitleOverlay {
    private TitleOverlay() {
    }

    public static void render(DrawContext ctx) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        String sub = "v" + KiviClient.VERSION + "  |  Minecraft " + KiviClient.MC_VERSION;
        int w = Math.max(tr.getWidth(KiviClient.NAME), tr.getWidth(sub)) + 14;
        int x = 6;
        int y = 6;
        ctx.fill(x, y, x + w, y + 28, Theme.HUD_BG);
        ctx.fill(x, y, x + 2, y + 28, Theme.ACCENT);
        ctx.drawText(tr, KiviClient.NAME, x + 8, y + 5, Theme.ACCENT, true);
        ctx.drawText(tr, sub, x + 8, y + 16, Theme.TEXT_DIM, true);
    }
}
