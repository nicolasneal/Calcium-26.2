package net.nicolas.calcium.mixin.client.particles;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.TerrainParticle;
import net.nicolas.calcium.core.client.particle.ParticleFadeProfile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SingleQuadParticle.class)
public abstract class ParticleFadeMixin extends Particle {

    @Unique private static final int BREAK_EXTRA_LIFETIME = 8;

    @Unique private ParticleFadeProfile calcium$profile;
    @Unique private long calcium$spawnTime;
    @Unique private boolean calcium$fadesAfterLifetime;
    @Unique private float calcium$sizeScale = 1.0F;
    @Unique private float calcium$alphaScale = 1.0F;

    protected ParticleFadeMixin(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void calcium$recordSpawnTime(CallbackInfo ci) {
        this.calcium$spawnTime = this.level.getGameTime();

        Object particle = this;
        if (particle instanceof TerrainParticle || particle instanceof BreakingItemParticle) {
            this.calcium$fadesAfterLifetime = true;
            this.lifetime += BREAK_EXTRA_LIFETIME;
        }
    }

    @Inject(method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V", at = @At("HEAD"))
    private void calcium$computeScales(CallbackInfo ci) {
        if (this.calcium$profile == null) {
            this.calcium$profile = ParticleFadeProfile.of(this.getClass());
        }

        if (!this.calcium$profile.hasEntrance() && !this.calcium$profile.hasExit()) {
            return;
        }

        this.calcium$sizeScale = 1.0F;
        this.calcium$alphaScale = 1.0F;

        float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float lived = Math.max(0.0F, this.level.getGameTime() - this.calcium$spawnTime + partialTick);

        if (this.calcium$profile.hasEntrance()) {
            this.calcium$apply(this.calcium$profile.entranceScale(lived), this.calcium$profile.entranceStyle());
        }

        if (this.calcium$profile.hasExit()) {
            float remaining = Math.max(0.0F, this.lifetime - this.age + 1 - partialTick);
            float fullDuration = this.calcium$profile.exitDuration();
            float duration = this.calcium$fadesAfterLifetime ? fullDuration : Math.min(fullDuration, Math.max(1.0F, (lived + remaining) * 0.5F));
            if (remaining < duration) {
                float progress = (duration - remaining) / duration;
                this.calcium$apply(ParticleFadeProfile.exitScale(progress), this.calcium$profile.exitStyle());
            }
        }
    }

    @ModifyExpressionValue(method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/SingleQuadParticle;getQuadSize(F)F"))
    private float calcium$scaleSize(float size) {
        return size * this.calcium$sizeScale;
    }

    @ModifyExpressionValue(method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/particle/SingleQuadParticle;alpha:F"))
    private float calcium$scaleAlpha(float alpha) {
        return alpha * this.calcium$alphaScale;
    }

    @ModifyExpressionValue(method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/SingleQuadParticle;getLayer()Lnet/minecraft/client/particle/SingleQuadParticle$Layer;"))
    private SingleQuadParticle.Layer calcium$useTranslucentLayer(SingleQuadParticle.Layer layer) {
        if (this.calcium$alphaScale >= 1.0F) {
            return layer;
        }

        if (layer == SingleQuadParticle.Layer.OPAQUE_TERRAIN) {
            return SingleQuadParticle.Layer.TRANSLUCENT_TERRAIN;
        }

        if (layer == SingleQuadParticle.Layer.OPAQUE_ITEMS) {
            return SingleQuadParticle.Layer.TRANSLUCENT_ITEMS;
        }

        return layer == SingleQuadParticle.Layer.OPAQUE ? SingleQuadParticle.Layer.TRANSLUCENT : layer;
    }

    @Unique private void calcium$apply(float scale, int style) {
        if ((style & ParticleFadeProfile.SIZE) != 0) {
            this.calcium$sizeScale *= scale;
        }

        if ((style & ParticleFadeProfile.FADE) != 0) {
            this.calcium$alphaScale *= scale;
        }
    }

}