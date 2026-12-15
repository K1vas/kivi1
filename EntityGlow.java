package dev.kivi.client.module.impl;

import dev.kivi.client.module.Category;
import dev.kivi.client.module.Module;
import dev.kivi.client.setting.BooleanSetting;
import dev.kivi.client.setting.NumberSetting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.HashSet;
import java.util.Set;

/** Outlines nearby entities with the vanilla glow effect (client-side only, singleplayer). */
public class EntityGlow extends Module {
    private final BooleanSetting players = add(new BooleanSetting("Players", true));
    private final BooleanSetting hostile = add(new BooleanSetting("Hostile", true));
    private final BooleanSetting passive = add(new BooleanSetting("Passive", false));
    private final NumberSetting range = add(new NumberSetting("Range", 48, 8, 128, 1));

    private final Set<Integer> glowing = new HashSet<>();

    public EntityGlow() {
        super("EntityGlow", "Outlines nearby entities through walls (singleplayer)", Category.RENDER, true);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity player = mc().player;
        ClientWorld world = mc().world;
        if (player == null || world == null) {
            return;
        }

        Set<Integer> current = new HashSet<>();
        for (Entity entity : world.getEntities()) {
            if (entity == player || !(entity instanceof LivingEntity)) {
                continue;
            }
            if (player.distanceTo(entity) > range.get()) {
                continue;
            }
            boolean match = (entity instanceof PlayerEntity && players.get())
                    || (entity instanceof HostileEntity && hostile.get())
                    || (entity instanceof PassiveEntity && passive.get());
            if (match) {
                entity.setGlowing(true);
                current.add(entity.getId());
            }
        }

        for (int id : glowing) {
            if (!current.contains(id)) {
                Entity entity = world.getEntityById(id);
                if (entity != null) {
                    entity.setGlowing(false);
                }
            }
        }
        glowing.clear();
        glowing.addAll(current);
    }

    @Override
    protected void onDisable() {
        ClientWorld world = mc().world;
        if (world != null) {
            for (int id : glowing) {
                Entity entity = world.getEntityById(id);
                if (entity != null) {
                    entity.setGlowing(false);
                }
            }
        }
        glowing.clear();
    }
}
