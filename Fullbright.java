package dev.kivi.client.module.impl;

import dev.kivi.client.module.Category;
import dev.kivi.client.module.Module;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

/** Keeps a hidden, client-side night vision effect on the player. */
public class Fullbright extends Module {
    public Fullbright() {
        super("Fullbright", "See clearly in the dark", Category.RENDER, false);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity player = mc().player;
        if (player == null) {
            return;
        }
        // Long duration so the vanilla "ending soon" flicker never shows. No icon, no particles.
        player.addStatusEffect(new StatusEffectInstance(
                StatusEffects.NIGHT_VISION, 1000, 0, false, false, false));
    }

    @Override
    protected void onDisable() {
        ClientPlayerEntity player = mc().player;
        if (player == null) {
            return;
        }
        StatusEffectInstance current = player.getStatusEffect(StatusEffects.NIGHT_VISION);
        // Only remove our own hidden effect, never a real potion.
        if (current != null && !current.shouldShowIcon()) {
            player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }
}
