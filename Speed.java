package dev.kivi.client.module.impl;

import dev.kivi.client.module.Category;
import dev.kivi.client.module.Module;
import dev.kivi.client.setting.NumberSetting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.util.math.Vec3d;

public class Speed extends Module {
    /** Vanilla walking speed in blocks per tick (4.317 blocks per second). */
    private static final double BASE_SPEED = 0.2158;

    private final NumberSetting multiplier = add(new NumberSetting("Multiplier", 1.5, 1.0, 3.0, 0.1));

    public Speed() {
        super("Speed", "Moves faster on the ground and in the air (singleplayer)", Category.MOVEMENT, true);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity player = mc().player;
        if (player == null || mc().currentScreen != null) {
            return;
        }
        GameOptions options = mc().options;
        double forward = (options.forwardKey.isPressed() ? 1 : 0) - (options.backKey.isPressed() ? 1 : 0);
        double strafe = (options.leftKey.isPressed() ? 1 : 0) - (options.rightKey.isPressed() ? 1 : 0);
        if (forward == 0 && strafe == 0) {
            return;
        }
        double length = Math.sqrt(forward * forward + strafe * strafe);
        forward /= length;
        strafe /= length;

        double yaw = Math.toRadians(player.getYaw());
        double sin = Math.sin(yaw);
        double cos = Math.cos(yaw);
        double speed = BASE_SPEED * multiplier.get();

        Vec3d velocity = player.getVelocity();
        player.setVelocity(
                (strafe * cos - forward * sin) * speed,
                velocity.y,
                (forward * cos + strafe * sin) * speed);
    }
}
