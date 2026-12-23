package net.nicolas.calcium.mixin.client.particles;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.TerrainParticle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(SingleQuadParticle.class)
public abstract class ParticleFadeMixin extends Particle {

    @Unique private static final int SIZE = 1;
    @Unique private static final int FADE = 2;
    @Unique private static final int BOTH = SIZE | FADE;
    @Unique private static final float FINISHED_SCALE = 0.04F;
    @Unique private static final int BREAK_EXTRA_LIFETIME = 8;
    @Unique private static final float[] NONE = calcium$createProfile(0.0F, SIZE, 0.0F, SIZE);

    @Unique private static final Map<String, float[]> PROFILES = Map.ofEntries(
            Map.entry("BaseAshSmokeParticle", calcium$createProfile(0.25F, SIZE, 0.2F, FADE)),
            Map.entry("BreakingItemParticle", calcium$createProfile(0.0F, SIZE, 0.35F, FADE)),
            Map.entry("BubbleColumnUpParticle", calcium$createProfile(0.2F, SIZE, 0.0F, SIZE)),
            Map.entry("BubbleParticle", calcium$createProfile(0.35F, SIZE, 0.0F, SIZE)),
            Map.entry("CampfireSmokeParticle", calcium$createProfile(0.15F, SIZE, 0.0F, SIZE)),
            Map.entry("CritParticle", calcium$createProfile(0.45F, SIZE, 0.3F, FADE)),
            Map.entry("DragonBreathParticle", calcium$createProfile(0.2F, SIZE, 0.2F, FADE)),
            Map.entry("DripParticle$CoolingDripHangParticle", calcium$createProfile(0.15F, SIZE, 0.0F, SIZE)),
            Map.entry("DripParticle$DripHangParticle", calcium$createProfile(0.5F, SIZE, 0.0F, SIZE)),
            Map.entry("DripParticle$DripLandParticle", calcium$createProfile(0.0F, SIZE, 0.075F, FADE)),
            Map.entry("DustParticleBase", calcium$createProfile(0.25F, SIZE, 0.2F, FADE)),
            Map.entry("EmissiveRisingParticle", calcium$createProfile(0.75F, SIZE, 0.5F, FADE)),
            Map.entry("ExplodeParticle", calcium$createProfile(0.2F, SIZE, 0.35F, FADE)),
            Map.entry("FallingParticle", calcium$createProfile(0.25F, SIZE, 0.1F, FADE)),
            Map.entry("FlameParticle", calcium$createProfile(0.15F, SIZE, 0.0F, SIZE)),
            Map.entry("FlyStraightTowardsParticle", calcium$createProfile(0.3F, SIZE, 0.3F, FADE)),
            Map.entry("GeyserBaseParticle", calcium$createProfile(0.75F, SIZE, 0.65F, SIZE)),
            Map.entry("GeyserPlumeParticle", calcium$createProfile(0.75F, SIZE, 0.375F, SIZE)),
            Map.entry("GlowParticle", calcium$createProfile(0.375F, SIZE, 0.25F, FADE)),
            Map.entry("GustParticle", calcium$createProfile(0.675F, SIZE, 0.35F, BOTH)),
            Map.entry("HeartParticle", calcium$createProfile(0.25F, SIZE, 0.15F, FADE)),
            Map.entry("NoteParticle", calcium$createProfile(0.375F, SIZE, 0.4F, FADE)),
            Map.entry("PlayerCloudParticle", calcium$createProfile(0.675F, SIZE, 0.25F, FADE)),
            Map.entry("PortalParticle", calcium$createProfile(0.25F, FADE, 0.35F, BOTH)),
            Map.entry("SculkChargeParticle", calcium$createProfile(0.375F, SIZE, 0.3F, FADE)),
            Map.entry("SculkChargePopParticle", calcium$createProfile(0.35F, SIZE, 0.3F, FADE)),
            Map.entry("SimpleVerticalParticle", calcium$createProfile(0.25F, SIZE, 0.15F, FADE)),
            Map.entry("SnowflakeParticle", calcium$createProfile(0.45F, SIZE, 0.25F, FADE)),
            Map.entry("SpellParticle", calcium$createProfile(0.35F, SIZE, 0.375F, FADE)),
            Map.entry("SquidInkParticle", calcium$createProfile(0.25F, SIZE, 0.175F, FADE)),
            Map.entry("SulfurBubbleParticle", calcium$createProfile(0.35F, SIZE, 0.0F, SIZE)),
            Map.entry("SuspendedParticle", calcium$createProfile(0.15F, SIZE, 0.3F, FADE)),
            Map.entry("TerrainParticle", calcium$createProfile(0.0F, SIZE, 0.35F, FADE)),
            Map.entry("TrailParticle", calcium$createProfile(0.35F, SIZE, 0.35F, FADE)),
            Map.entry("TrialSpawnerDetectionParticle", calcium$createProfile(0.15F, SIZE, 0.35F, FADE)),
            Map.entry("VibrationSignalParticle", calcium$createProfile(0.75F, SIZE, 0.0F, SIZE)),
            Map.entry("WakeParticle", calcium$createProfile(0.3F, SIZE, 0.65F, FADE)),
            Map.entry("WaterCurrentDownParticle", calcium$createProfile(0.35F, SIZE, 0.0F, SIZE)),
            Map.entry("WaterDropParticle", calcium$createProfile(0.3F, SIZE, 0.85F, FADE))
    );

    @Unique private float[] calcium$profile;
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
            this.calcium$profile = calcium$findProfile(this.getClass());
        }

        this.calcium$sizeScale = 1.0F;
        this.calcium$alphaScale = 1.0F;

        float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float lived = Math.max(0.0F, this.level.getGameTime() - this.calcium$spawnTime + partialTick);

        float entranceRate = this.calcium$profile[0];
        if (entranceRate > 0.0F) {
            this.calcium$apply(1.0F - (float) Math.pow(1.0F - entranceRate, lived), (int) this.calcium$profile[1]);
        }

        float exitRate = this.calcium$profile[2];
        if (exitRate > 0.0F) {
            float remaining = Math.max(0.0F, this.lifetime - this.age + 1 - partialTick);
            float fullDuration = (float) (Math.log(FINISHED_SCALE) / Math.log(1.0F - exitRate));
            float duration = this.calcium$fadesAfterLifetime ? fullDuration : Math.min(fullDuration, Math.max(1.0F, (lived + remaining) * 0.5F));
            if (remaining < duration) {
                float progress = (duration - remaining) / duration;
                this.calcium$apply((float) Math.pow(1.0F - exitRate, progress * fullDuration), (int) this.calcium$profile[3]);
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
        if ((style & SIZE) != 0) {
            this.calcium$sizeScale *= scale;
        }

        if ((style & FADE) != 0) {
            this.calcium$alphaScale *= scale;
        }
    }

    @Unique private static float[] calcium$findProfile(Class<?> type) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            String name = current.getName();
            float[] profile = PROFILES.get(name.substring(name.lastIndexOf('.') + 1));
            if (profile != null) {
                return profile;
            }
        }

        return NONE;
    }

    @Unique private static float[] calcium$createProfile(float entranceRate, int entranceStyle, float exitRate, int exitStyle) {
        return new float[]{entranceRate, entranceStyle, exitRate, exitStyle};
    }

}