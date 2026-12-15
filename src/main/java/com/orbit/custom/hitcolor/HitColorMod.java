package com.orbit.custom.hitcolor;

import com.orbit.custom.shared.ModConfig;
import com.orbit.custom.shared.ModKeys;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class HitColorMod implements ClientModInitializer {
    public static final ModConfig CONFIG = new ModConfig("hitcolor", 54);

    @Override public void onInitializeClient() { CONFIG.save(); }

    public static void tick() {
        ModKeys.tick(MinecraftClient.getInstance(), CONFIG, "HitColor", "Aim tint with full HSV color", true);
    }

    public static boolean isTarget(Entity entity) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!CONFIG.enabled || CONFIG.opacity <= 0f || mc.player == null || mc.world == null) return false;
        if (!(entity instanceof LivingEntity) || entity == mc.getCameraEntity()) return false;
        if (CONFIG.playersOnly && !(entity instanceof PlayerEntity)) return false;
        return mc.result != null && mc.result.entity == entity;
    }

    /**
     * True when the armor worn by this entity should be tinted as well. It requires the entity itself to be
     * the highlighted target, so "Players only" applies to armor too (no armor tint on non-player entities).
     */
    public static boolean isArmorTarget(Entity entity) {
        return CONFIG.armorOverlay && isTarget(entity);
    }
}
