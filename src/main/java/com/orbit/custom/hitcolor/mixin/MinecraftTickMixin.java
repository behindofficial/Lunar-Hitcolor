package com.orbit.custom.hitcolor.mixin;

import com.orbit.custom.hitcolor.HitColorMod;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftTickMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void orbitHitColorKeys(CallbackInfo ci) { HitColorMod.tick(); }
}
