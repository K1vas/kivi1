package dev.kivi.client.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** Small drawing helpers shared by the HUD modules. */
public final class HudRenderer {
    public static final int LABEL_HEIGHT = 12;

    private HudRenderer() {
    }

    private static TextRenderer font() {
        return MinecraftClient.getInstance().textRenderer;
    }

    /** Draws a label with an accent bar on its left edge. Returns the label width. */
    public static int labelLeft(DrawContext ctx, String text, int x, int y, int textColor) {
        TextRenderer tr = font();
        int w = tr.getWidth(text) + 8;
        ctx.fill(x, y, x + w, y + LABEL_HEIGHT, Theme.HUD_BG);
        ctx.fill(x, y, x + 2, y + LABEL_HEIGHT, Theme.ACCENT);
        ctx.drawText(tr, text, x + 5, y + 2, textColor, true);
        return w;
    }

    /** Draws a label whose right edge is at {@code rightX}, with an accent bar on the right. */
    public static void labelRight(DrawContext ctx, String text, int rightX, int y, int textColor) {
        TextRenderer tr = font();
        int w = tr.getWidth(text) + 8;
        int x = rightX - w;
        ctx.fill(x, y, rightX, y + LABEL_HEIGHT, Theme.HUD_BG);
        ctx.fill(rightX - 2, y, rightX, y + LABEL_HEIGHT, Theme.ACCENT);
        ctx.drawText(tr, text, x + 3, y + 2, textColor, true);
    }
}
