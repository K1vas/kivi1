package dev.kivi.client.module.impl;

import dev.kivi.client.module.Category;
import dev.kivi.client.module.Module;
import dev.kivi.client.setting.BooleanSetting;
import dev.kivi.client.ui.HudRenderer;
import dev.kivi.client.ui.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;

import java.util.Locale;

public class InfoHud extends Module {
    private final BooleanSetting coordinates = add(new BooleanSetting("Coordinates", true));
    private final BooleanSetting fps = add(new BooleanSetting("FPS", true));
    private final BooleanSetting ping = add(new BooleanSetting("Ping", true));

    public InfoHud() {
        super("Info", "Coordinates, FPS and ping", Category.HUD, false);
        loadEnabled(true);
    }

    @Override
    public void onHudRender(DrawContext context) {
        ClientPlayerEntity player = mc().player;
        if (player == null) {
            return;
        }
        int x = 4;
        int y = 22;
        int step = HudRenderer.LABEL_HEIGHT + 2;

        if (coordinates.get()) {
            String text = String.format(Locale.ROOT, "XYZ  %.1f  %.1f  %.1f",
                    player.getX(), player.getY(), player.getZ());
            HudRenderer.labelLeft(context, text, x, y, Theme.TEXT);
            y += step;
        }
        if (fps.get()) {
            HudRenderer.labelLeft(context, "FPS  " + mc().getCurrentFps(), x, y, Theme.TEXT);
            y += step;
        }
        if (ping.get()) {
            int latency = 0;
            ClientPlayNetworkHandler handler = mc().getNetworkHandler();
            if (handler != null) {
                PlayerListEntry entry = handler.getPlayerListEntry(player.getUuid());
                if (entry != null) {
                    latency = entry.getLatency();
                }
            }
            HudRenderer.labelLeft(context, "PING  " + latency + " ms", x, y, Theme.TEXT);
        }
    }
}
