package com.orbit.custom.hitcolor.mixin;

import com.orbit.custom.hitcolor.HitColorMod;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingRendererMixin {
    private boolean orbitWasBlending;

    @Inject(method = "renderModel", at = @At("HEAD"))
    private void orbitApplyHitTint(LivingEntity entity, CallbackInfo ci) {
        if (!HitColorMod.isTarget(entity)) return;
        orbitWasBlending = GL11.glIsEnabled(GL11.GL_BLEND);
        int color = HitColorMod.CONFIG.color;
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(((color >> 16) & 255) / 255f, ((color >> 8) & 255) / 255f,
                (color & 255) / 255f, HitColorMod.CONFIG.opacity);
    }

    @Inject(method = "renderModel", at = @At("TAIL"))
    private void orbitResetHitTint(LivingEntity entity, CallbackInfo ci) {
        if (!HitColorMod.isTarget(entity)) return;
        GL11.glColor4f(1f, 1f, 1f, 1f);
        if (!orbitWasBlending) GL11.glDisable(GL11.GL_BLEND);
    }
}
