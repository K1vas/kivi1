package dev.kivi.client.module.impl;

import dev.kivi.client.module.Category;
import dev.kivi.client.module.Module;
import net.minecraft.client.network.ClientPlayerEntity;

public class AutoSprint extends Module {
    public AutoSprint() {
        super("AutoSprint", "Sprints automatically while you hold forward", Category.MOVEMENT, false);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity player = mc().player;
        if (player == null || mc().currentScreen != null) {
            return;
        }
        boolean forward = mc().options.forwardKey.isPressed();
        if (forward && !player.isSneaking() && !player.horizontalCollision
                && player.getHungerManager().getFoodLevel() > 6) {
            player.setSprinting(true);
        }
    }
}
