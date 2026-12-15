package com.orbit.custom.hitcolor.mixin;

import com.orbit.custom.hitcolor.HitColorMod;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.entity.LivingEntity;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tints worn armor with the same color/opacity as the highlighted entity when "Armor overlay" is on.
 *
 * Vanilla sets the armor color from these four fields right before drawing each armor piece
 * (leather pieces multiply their dye color into red/green/blue), so overriding them for the duration of
 * renderFeature tints the armor without touching any other rendering. Enchantment glint is drawn with its
 * own color and is left as-is.
 */
@Mixin(ArmorFeatureRenderer.class)
public abstract class ArmorFeatureRendererMixin {
    @Shadow protected float alpha;
    @Shadow protected float red;
    @Shadow protected float green;
    @Shadow protected float blue;

    private boolean orbitArmorTinted;
    private boolean orbitArmorWasBlending;

    @Inject(method = "renderFeature", at = @At("HEAD"))
    private void orbitApplyArmorTint(LivingEntity entity, float handSwing, float handSwingAmount, float tickDelta,
                                     float age, float headYaw, float headPitch, float scale, int slot, CallbackInfo ci) {
        orbitArmorTinted = HitColorMod.isArmorTarget(entity);
        if (!orbitArmorTinted) return;
        int color = HitColorMod.CONFIG.color;
        float r = ((color >> 16) & 255) / 255f;
        float g = ((color >> 8) & 255) / 255f;
        float b = (color & 255) / 255f;
        float a = HitColorMod.CONFIG.opacity;

        red = r; green = g; blue = b; alpha = a;

        // Blend state is restored per piece because the enchantment glint pass turns blending off.
        orbitArmorWasBlending = GL11.glIsEnabled(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        // Set the live color too, so the tint still applies when vanilla's cached color already matches it.
        GL11.glColor4f(r, g, b, a);
    }

    @Inject(method = "renderFeature", at = @At("TAIL"))
    private void orbitResetArmorTint(LivingEntity entity, float handSwing, float handSwingAmount, float tickDelta,
                                     float age, float headYaw, float headPitch, float scale, int slot, CallbackInfo ci) {
        if (!orbitArmorTinted) return;
        orbitArmorTinted = false;
        red = 1f; green = 1f; blue = 1f; alpha = 1f;
        GL11.glColor4f(1f, 1f, 1f, 1f);
        if (!orbitArmorWasBlending) GL11.glDisable(GL11.GL_BLEND);
    }
}
