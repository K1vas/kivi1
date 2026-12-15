package dev.kivi.client.module.impl;

import dev.kivi.client.module.Category;
import dev.kivi.client.module.Module;
import dev.kivi.client.setting.NumberSetting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerAbilities;

public class Flight extends Module {
    private static final float VANILLA_FLY_SPEED = 0.05f;

    private final NumberSetting speed = add(new NumberSetting("Speed", 0.1, 0.05, 0.5, 0.01));

    public Flight() {
        super("Flight", "Creative-style flying in singleplayer (double-tap jump)", Category.MOVEMENT, true);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity player = mc().player;
        if (player == null) {
            return;
        }
        PlayerAbilities abilities = player.getAbilities();
        abilities.allowFlying = true;
        abilities.setFlySpeed(speed.getFloat());
    }

    @Override
    protected void onDisable() {
        ClientPlayerEntity player = mc().player;
        if (player == null) {
            return;
        }
        PlayerAbilities abilities = player.getAbilities();
        abilities.setFlySpeed(VANILLA_FLY_SPEED);
        if (!player.isCreative() && !player.isSpectator()) {
            abilities.allowFlying = false;
            abilities.flying = false;
        }
    }
}
