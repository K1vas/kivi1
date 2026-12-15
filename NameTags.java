package dev.kivi.client.module.impl;

import dev.kivi.client.module.Category;
import dev.kivi.client.module.Module;
import dev.kivi.client.setting.BooleanSetting;
import dev.kivi.client.setting.NumberSetting;
import dev.kivi.client.ui.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

/** A compact player-information HUD. It lists tracked players regardless of line of sight. */
public class NameTags extends Module {
    private final NumberSetting range = add(new NumberSetting("Range", 64, 8, 128, 1));
    private final BooleanSetting heldItem = add(new BooleanSetting("Held item", true));
    private final BooleanSetting armor = add(new BooleanSetting("Armor", true));

    public NameTags() {
        super("NameTags", "Player names, held item and armor in the HUD", Category.RENDER, false);
    }

    @Override
    public void onHudRender(DrawContext context) {
        if (mc().player == null || mc().world == null) return;
        int x = 6;
        int y = 42;
        for (PlayerEntity target : mc().world.getPlayers()) {
            if (target == mc().player || mc().player.distanceTo(target) > range.get()) continue;
            StringBuilder line = new StringBuilder(target.getGameProfile().getName());
            if (heldItem.get()) {
                ItemStack stack = target.getMainHandStack();
                line.append("  |  ").append(stack.isEmpty() ? "Empty hand" : stack.getName().getString());
            }
            if (armor.get()) {
                line.append("  |  ");
                line.append(itemName(target.getEquippedStack(EquipmentSlot.HEAD))).append(" / ");
                line.append(itemName(target.getEquippedStack(EquipmentSlot.CHEST))).append(" / ");
                line.append(itemName(target.getEquippedStack(EquipmentSlot.LEGS))).append(" / ");
                line.append(itemName(target.getEquippedStack(EquipmentSlot.FEET)));
            }
            String text = line.toString();
            int width = mc().textRenderer.getWidth(text) + 10;
            context.fill(x, y, x + width, y + 13, Theme.HUD_BG);
            context.fill(x, y, x + 2, y + 13, Theme.ACCENT);
            context.drawText(mc().textRenderer, text, x + 5, y + 3, Theme.TEXT, true);
            y += 15;
        }
    }

    private static String itemName(ItemStack stack) {
        return stack.isEmpty() ? "-" : stack.getName().getString();
    }
}
